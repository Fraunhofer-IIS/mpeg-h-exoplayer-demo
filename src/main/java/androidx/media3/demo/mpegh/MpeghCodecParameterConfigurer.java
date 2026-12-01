/*-----------------------------------------------------------------------------
Software License for The Fraunhofer FDK MPEG-H Software

Copyright (c) 2020 - 2026 Fraunhofer-Gesellschaft zur Förderung der angewandten
Forschung e.V. and Contributors
All rights reserved.

1. INTRODUCTION

The "Fraunhofer FDK MPEG-H Software" is software that implements the ISO/MPEG
MPEG-H 3D Audio standard for digital audio or related system features. Patent
licenses for necessary patent claims for the Fraunhofer FDK MPEG-H Software
(including those of Fraunhofer), for the use in commercial products and
services, may be obtained from the respective patent owners individually and/or
from Via LA (www.via-la.com).

Fraunhofer supports the development of MPEG-H products and services by offering
additional software, documentation, and technical advice. In addition, it
operates the MPEG-H Trademark Program to ease interoperability testing of end-
products. Please visit www.mpegh.com for more information.

2. COPYRIGHT LICENSE

Redistribution and use in source and binary forms, with or without modification,
are permitted without payment of copyright license fees provided that you
satisfy the following conditions:

* You must retain the complete text of this software license in redistributions
of the Fraunhofer FDK MPEG-H Software or your modifications thereto in source
code form.

* You must retain the complete text of this software license in the
documentation and/or other materials provided with redistributions of
the Fraunhofer FDK MPEG-H Software or your modifications thereto in binary form.
You must make available free of charge copies of the complete source code of
the Fraunhofer FDK MPEG-H Software and your modifications thereto to recipients
of copies in binary form.

* The name of Fraunhofer may not be used to endorse or promote products derived
from the Fraunhofer FDK MPEG-H Software without prior written permission.

* You may not charge copyright license fees for anyone to use, copy or
distribute the Fraunhofer FDK MPEG-H Software or your modifications thereto.

* Your modified versions of the Fraunhofer FDK MPEG-H Software must carry
prominent notices stating that you changed the software and the date of any
change. For modified versions of the Fraunhofer FDK MPEG-H Software, the term
"Fraunhofer FDK MPEG-H Software" must be replaced by the term "Third-Party
Modified Version of the Fraunhofer FDK MPEG-H Software".

3. No PATENT LICENSE

NO EXPRESS OR IMPLIED LICENSES TO ANY PATENT CLAIMS, including without
limitation the patents of Fraunhofer, ARE GRANTED BY THIS SOFTWARE LICENSE.
Fraunhofer provides no warranty of patent non-infringement with respect to this
software. You may use this Fraunhofer FDK MPEG-H Software or modifications
thereto only for purposes that are authorized by appropriate patent licenses.

4. DISCLAIMER

This Fraunhofer FDK MPEG-H Software is provided by Fraunhofer on behalf of the
copyright holders and contributors "AS IS" and WITHOUT ANY EXPRESS OR IMPLIED
WARRANTIES, including but not limited to the implied warranties of
merchantability and fitness for a particular purpose. IN NO EVENT SHALL THE
COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE for any direct, indirect,
incidental, special, exemplary, or consequential damages, including but not
limited to procurement of substitute goods or services; loss of use, data, or
profits, or business interruption, however caused and on any theory of
liability, whether in contract, strict liability, or tort (including
negligence), arising in any way out of the use of this software, even if
advised of the possibility of such damage.

5. CONTACT INFORMATION

Fraunhofer Institute for Integrated Circuits IIS
Attention: Division Audio and Media Technologies - MPEG-H FDK
Am Wolfsmantel 33
91058 Erlangen, Germany
www.iis.fraunhofer.de/amm
amm-info@iis.fraunhofer.de
-----------------------------------------------------------------------------*/
package androidx.media3.demo.mpegh;

import android.util.Log;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.decoder.mpegh.MpeghAudioRenderer;
import androidx.media3.demo.mpegh.common.MpeghDrcSettings;
import androidx.media3.demo.mpegh.common.MpeghPlaybackSettings;
import androidx.media3.demo.mpegh.mpeghui.MpeghXmlConverter;
import androidx.media3.exoplayer.CodecParameters;
import androidx.media3.exoplayer.ExoPlayer;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Applies MPEG-H specific {@link CodecParameters} to an {@link ExoPlayer} and keeps the MPEG-H UI
 * "persistence buffer" (a small opaque UI state blob produced by the decoder) in sync with local
 * storage.
 */
@UnstableApi
final class MpeghCodecParameterConfigurer {

  private static final String TAG = MpeghCodecParameterConfigurer.class.getSimpleName();
  private static final int MAX_PERSISTENCE_STORAGE = 8192;

  // Shared across all instances (process lifetime) so that writing the persistence dump to disk
  // never happens inline on whatever thread the player invokes the audio-codec-parameters-change
  // listener from (potentially a playback/decoder thread, where blocking disk I/O risks audio
  // glitches).
  private static final ExecutorService PERSISTENCE_WRITE_EXECUTOR =
      Executors.newSingleThreadExecutor();

  private final ByteBuffer persistenceBuffer;

  // Guards persistenceBuffer's position/limit/content: configure() reads and repositions it on
  // the calling (UI) thread, while the audio-codec-parameters-change listener below mutates it
  // from whatever thread the player invokes that callback on (potentially a playback/decoder
  // thread) -- without this, concurrent access from those two paths could corrupt the buffer's
  // internal state, since ByteBuffer itself is not thread-safe.
  private final Object persistenceBufferLock = new Object();

  /**
   * Creates an instance whose persistence buffer is backed by {@link
   * MpeghPlaybackSettings#getPersistenceDumpPath()}.
   *
   * <p>The path is resolved lazily, on each access, rather than being captured once at construction
   * time: callers may construct this class before {@link MpeghPlaybackSettings#loadFromPreferences}
   * has run (which is what actually populates the persistence dump path), so caching it here would
   * silently disable persistence for the lifetime of the instance.
   */
  MpeghCodecParameterConfigurer() {
    this.persistenceBuffer = ByteBuffer.allocateDirect(MAX_PERSISTENCE_STORAGE);
  }

  /**
   * Applies the current MPEG-H settings to {@code player} and registers a listener that keeps
   * responding to subsequent MPEG-H UI configuration/persistence-buffer changes.
   *
   * @param player Player to configure
   * @param uiThreadExecutor Callback used to post work that must run on the UI thread
   * @param osdConfigListener Callback invoked (via {@code uiThreadExecutor}) with new MPEG-H UI XML
   *     configuration whenever the decoder reports one
   */
  void configure(
      ExoPlayer player, Consumer<Runnable> uiThreadExecutor, Consumer<String> osdConfigListener) {

    synchronized (persistenceBufferLock) {
      // configure() may run more than once against this instance (e.g. the player is released and
      // re-created across the host activity's lifecycle), and a prior run may have left
      // persistenceBuffer's position/limit reflecting an earlier read. Reset position/limit before
      // reading so the file's contents actually fit and stale state doesn't linger.
      persistenceBuffer.clear();

      String persistenceStoragePath = MpeghPlaybackSettings.getPersistenceDumpPath();
      if (new File(persistenceStoragePath).exists()) {
        try (RandomAccessFile persistenceDump = new RandomAccessFile(persistenceStoragePath, "r")) {
          FileChannel channel = persistenceDump.getChannel();
          int totalBytesRead = 0;
          int bytesRead;
          // A single read() call isn't guaranteed to fill the buffer; loop until it's full or the
          // file is exhausted so a short first read doesn't silently drop the tail of the dump.
          while (persistenceBuffer.hasRemaining()
              && (bytesRead = channel.read(persistenceBuffer)) != -1) {
            totalBytesRead += bytesRead;
          }
          if (totalBytesRead == 0) {
            Log.w(TAG, "MPEG-H UI persistence dump at " + persistenceStoragePath + " is empty");
          }
        } catch (IOException e) {
          Log.w(TAG, "no persistence dump file available", e);
        }
      }
      // Hand the decoder the full MAX_PERSISTENCE_STORAGE bytes, not just the bytes read above:
      // MpeghUiCommandHelper#setPersistenceStorage sizes the decoder's storage by remaining(), and
      // the native UI manager can only write back as much state as that storage holds. Bounding
      // the buffer to the bytes read would give the decoder a 0-byte storage when no dump exists
      // yet, so the dump written back on release would stay empty forever. Zero the unused tail
      // so no stale content from a previous read lingers in this reused direct buffer.
      while (persistenceBuffer.hasRemaining()) {
        persistenceBuffer.put((byte) 0);
      }
      persistenceBuffer.rewind();

      // Target layout, output mode, and the persistence buffer are independent codec-parameter
      // keys (see MpeghAudioRenderer's handling of each), so applying them via a single builder in
      // one call is safe and saves two round-trips into the player/decoder. This does NOT extend to
      // the UI-command sends below: those all share one key that the decoder treats as an additive
      // "add one command" event per call (see MpeghAudioRenderer#CODEC_PARAM_MPEGH_UI_COMMAND), so
      // combining them would silently drop all but the last command instead of queuing all of them.
      setAudioCodecParameter(
          player,
          b ->
              b.setByteBuffer(
                  MpeghAudioRenderer.CODEC_PARAM_MPEGH_UI_PERSISTENCE_BUFFER, persistenceBuffer));
    }

    // Set preferred Audio Language for MPEG-H
    sendMpeghUiCommand(
        player,
        MpeghXmlConverter.UI_EVENT_TYPE.AUDIO_LANGUAGE_SELECTED,
        0,
        MpeghPlaybackSettings.getAudioLanguage().getShortString());

    // Set preferred Label/Interface Language for MPEG-H
    sendMpeghUiCommand(
        player,
        MpeghXmlConverter.UI_EVENT_TYPE.INTERFACE_LANGUAGE_SELECTED,
        0,
        MpeghPlaybackSettings.getLabelLanguage().getShortString());

    // Set Accessibility Mode for MPEG-H
    sendMpeghUiCommand(
        player,
        MpeghXmlConverter.UI_EVENT_TYPE.ACCESSIBILITY_PREFERENCE,
        0,
        MpeghPlaybackSettings.getAccessibilityMode().getValue());

    // Set Target Device Loudness for MPEG-H
    sendMpeghUiCommand(
        player,
        MpeghXmlConverter.UI_EVENT_TYPE.TARGET_LOUDNESS,
        0,
        MpeghDrcSettings.getTargetDevice().getValue());

    // Set DRC Effect for MPEG-H
    sendMpeghUiCommand(
        player,
        MpeghXmlConverter.UI_EVENT_TYPE.DRC_SELECTED,
        0,
        MpeghDrcSettings.getEffectType().getValue());

    // Set Album Mode for MPEG-H
    sendMpeghUiCommand(
        player, MpeghXmlConverter.UI_EVENT_TYPE.ALBUM_MODE, 0, MpeghDrcSettings.isAlbumMode());

    // Set Boost Factor for MPEG-H
    sendMpeghUiCommand(
        player, MpeghXmlConverter.UI_EVENT_TYPE.DRC_BOOST, 0, MpeghDrcSettings.getBoostFactor());

    // Set Compress Factor for MPEG-H
    sendMpeghUiCommand(
        player,
        MpeghXmlConverter.UI_EVENT_TYPE.DRC_COMPRESS,
        0,
        MpeghDrcSettings.getCompressFactor());

    ArrayList<String> filterKeys = new ArrayList<>();
    filterKeys.add(MpeghAudioRenderer.CODEC_PARAM_MPEGH_UI_CONFIG);
    filterKeys.add(MpeghAudioRenderer.CODEC_PARAM_MPEGH_UI_PERSISTENCE_BUFFER);

    player.addAudioCodecParametersChangeListener(
        codecParameters -> {
          if (codecParameters.get(MpeghAudioRenderer.CODEC_PARAM_MPEGH_UI_CONFIG) != null) {
            // if an MPEG-H UI configuration change is detected, hand the configuration on to the
            // MPEG-H UI
            String osdXml =
                (String)
                    Objects.requireNonNull(
                        codecParameters.get(MpeghAudioRenderer.CODEC_PARAM_MPEGH_UI_CONFIG));
            Log.i(TAG, "AudioSceneConfig =\n");
            for (String t : osdXml.split("\n")) {
              Log.i(TAG, t);
            }
            uiThreadExecutor.accept(() -> osdConfigListener.accept(osdXml));
          }

          if (codecParameters.get(MpeghAudioRenderer.CODEC_PARAM_MPEGH_UI_PERSISTENCE_BUFFER)
              != null) {
            byte[] persistenceSnapshot;
            synchronized (persistenceBufferLock) {
              ByteBuffer tmp =
                  (ByteBuffer)
                      codecParameters.get(
                          MpeghAudioRenderer.CODEC_PARAM_MPEGH_UI_PERSISTENCE_BUFFER);
              if (tmp != null) {
                // Rewind (not clear()) before comparing: position resets to 0, but limit is left
                // alone since it already reflects each buffer's real content length, not capacity.
                tmp.rewind();
                persistenceBuffer.rewind();
                if (!tmp.equals(persistenceBuffer)) {
                  if (tmp.remaining() > persistenceBuffer.capacity()) {
                    Log.w(
                        TAG,
                        "MPEG-H UI persistence buffer ("
                            + tmp.remaining()
                            + " bytes) exceeds the storage capacity ("
                            + persistenceBuffer.capacity()
                            + " bytes); dropping update");
                  } else {
                    // Reopen the full capacity before writing: persistenceBuffer's limit currently
                    // reflects the *previous* content's length, which may be shorter than tmp even
                    // though tmp still fits within the buffer's actual capacity.
                    persistenceBuffer.clear();
                    persistenceBuffer.put(tmp);
                    // Bound the buffer back down to just the bytes copied above, so remaining()
                    // reflects tmp's real length.
                    persistenceBuffer.flip();
                  }
                }
              }
              // Snapshot the buffer's current content into an independent array while still holding
              // the lock, so the snapshot is consistent with whatever was just written above
              // instead
              // of racing a concurrent configure() call (on another thread) that repositions or
              // refills persistenceBuffer.
              persistenceBuffer.rewind();
              persistenceSnapshot = new byte[persistenceBuffer.remaining()];
              persistenceBuffer.get(persistenceSnapshot);
              persistenceBuffer.rewind();
            }

            String currentPersistenceStoragePath = MpeghPlaybackSettings.getPersistenceDumpPath();
            PERSISTENCE_WRITE_EXECUTOR.execute(
                () -> writePersistenceSnapshot(currentPersistenceStoragePath, persistenceSnapshot));
          }
        },
        filterKeys);
  }

  /**
   * Writes {@code data} to {@code path}, replacing its previous contents. Intended to run on {@link
   * #PERSISTENCE_WRITE_EXECUTOR}, off the caller's thread.
   *
   * @param path File path to write the MPEG-H UI persistence dump to
   * @param data Snapshot of the persistence buffer's contents to write
   */
  private static void writePersistenceSnapshot(String path, byte[] data) {
    try (RandomAccessFile persistenceDump = new RandomAccessFile(path, "rw")) {
      FileChannel channel = persistenceDump.getChannel();
      ByteBuffer buffer = ByteBuffer.wrap(data);
      // A single write() call isn't guaranteed to consume the whole buffer; loop until it does,
      // bailing out if a call makes no progress instead of looping forever.
      while (buffer.hasRemaining()) {
        int bytesWritten = channel.write(buffer);
        if (bytesWritten <= 0) {
          Log.w(TAG, "unable to write persistence storage to " + path + ": write() stalled");
          return;
        }
      }
      // Truncate away any bytes left over from a previous, longer write: without this, a
      // shorter persistence payload would leave the old file's stale tail on disk, which the
      // next configure() call would then read back in as if it were still valid data.
      channel.truncate(data.length);
    } catch (IOException e) {
      Log.w(TAG, "unable to write persistence storage to " + path, e);
    }
  }

  /**
   * Builds a {@link CodecParameters} value via {@code configurer} and applies it to the player.
   *
   * @param player Player to apply the parameter to
   * @param configurer Callback that sets the desired parameter(s) on the given builder
   */
  private void setAudioCodecParameter(
      ExoPlayer player, Consumer<CodecParameters.Builder> configurer) {
    CodecParameters.Builder codecParametersBuilder = new CodecParameters.Builder();
    configurer.accept(codecParametersBuilder);
    player.setAudioCodecParameters(codecParametersBuilder.build());
  }

  /**
   * Generates an MPEG-H UI command XML event and sends it to the player as an audio codec
   * parameter.
   *
   * @param player Player to send the command to
   * @param eventType UI_EVENT_TYPE of the command to send
   * @param priority Integer value containing the priority of the XML event
   * @param value Object containing the value of the XML event
   */
  private void sendMpeghUiCommand(
      ExoPlayer player, MpeghXmlConverter.UI_EVENT_TYPE eventType, int priority, Object value) {
    String command = MpeghXmlConverter.generateGeneralXmlEvent(eventType, priority, value);
    setAudioCodecParameter(
        player, b -> b.setString(MpeghAudioRenderer.CODEC_PARAM_MPEGH_UI_COMMAND, command));
  }
}
