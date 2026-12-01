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
/* *********************************************************************************
 *
 * This file was originally licensed under the Apache 2.0 (see license note below).
 * Fraunhofer has modified this file (2023 - 2026) and all modifications are
 * proprietary licensed and may not be used under Apache-2.0.
 *
 * *********************************************************************************/
/*
 * Copyright (C) 2016 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
/* *********************************************************************************
 *
 * Modified by Fraunhofer IIS (2023 - 2026):
 * - Adapted package
 * - Added handling for MPEG-H System Settings
 *
 * *********************************************************************************/
package androidx.media3.demo.mpegh;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.JsonReader;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.ExpandableListView.OnChildClickListener;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaItem.ClippingConfiguration;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.common.util.Util;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSourceInputStream;
import androidx.media3.datasource.DataSourceUtil;
import androidx.media3.datasource.DataSpec;
import androidx.media3.demo.mpegh.common.MpeghAccessibilityMode;
import androidx.media3.demo.mpegh.common.MpeghAudioLanguage;
import androidx.media3.demo.mpegh.common.MpeghDrcSettings;
import androidx.media3.demo.mpegh.common.MpeghLabelLanguage;
import androidx.media3.demo.mpegh.common.MpeghPlaybackSettings;
import androidx.media3.exoplayer.RenderersFactory;
import androidx.media3.exoplayer.offline.DownloadService;
import androidx.preference.PreferenceManager;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** An activity for selecting from a list of media samples. */
@UnstableApi
public class SampleChooserActivity extends AppCompatActivity
    implements DownloadTracker.Listener, OnChildClickListener {

  private static final String TAG = "SampleChooserActivity";
  private static final String GROUP_POSITION_PREFERENCE_KEY = "sample_chooser_group_position";
  private static final String CHILD_POSITION_PREFERENCE_KEY = "sample_chooser_child_position";

  // Start region MPEG-H System Settings: constants declaration
  // MPEG-H DRC boost/compress factor range is [0.0, 1.0]; the SeekBar represents it as an integer
  // progress in [0, 10], scaled down by 10 to get the stored float value.
  private static final int DRC_FACTOR_SEEKBAR_MIN = 0;
  private static final int DRC_FACTOR_SEEKBAR_MAX = 10;
  private static final float DRC_FACTOR_SEEKBAR_SCALE = 10;

  // MPEG-H WebView scaling factor range is [0.5, 1.5]; the SeekBar represents it as an integer
  // progress in [50, 150], scaled down by 100 to get the stored float value.
  private static final int WEBVIEW_SCALING_FACTOR_SEEKBAR_MIN = 50;
  private static final int WEBVIEW_SCALING_FACTOR_SEEKBAR_MAX = 150;
  private static final float WEBVIEW_SCALING_FACTOR_SEEKBAR_SCALE = 100;
  // End region MPEG-H System Settings: constants declaration

  private String[] uris;
  private boolean useExtensionRenderers;
  private DownloadTracker downloadTracker;
  private SampleAdapter sampleAdapter;
  private MenuItem preferExtensionDecodersMenuItem;
  private MenuItem mpeghAlbumModeMenuItem; // Variable declaration for MPEG-H System Settings
  private ExpandableListView sampleListView;
  @Nullable private MediaItem downloadMediaItemWaitingForNotificationPermission;
  private boolean notificationPermissionToastShown;

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.sample_chooser_activity);
    sampleAdapter = new SampleAdapter();
    sampleListView = findViewById(R.id.sample_list);

    sampleListView.setAdapter(sampleAdapter);
    sampleListView.setOnChildClickListener(this);

    Intent intent = getIntent();
    String dataUri = intent.getDataString();
    if (dataUri != null) {
      uris = new String[] {dataUri};
    } else {
      ArrayList<String> uriList = new ArrayList<>();
      AssetManager assetManager = getAssets();
      try {
        for (String asset : assetManager.list("")) {
          if (asset.endsWith(".exolist.json")) {
            uriList.add("asset:///" + asset);
          }
        }
      } catch (IOException e) {
        Log.e(TAG, "One or more sample lists failed to load", e);
        Toast.makeText(getApplicationContext(), R.string.sample_list_load_error, Toast.LENGTH_LONG)
            .show();
      }
      uris = new String[uriList.size()];
      uriList.toArray(uris);
      Arrays.sort(uris);
    }

    useExtensionRenderers = DemoUtil.useExtensionRenderers();
    downloadTracker = DemoUtil.getDownloadTracker(/* context= */ this);
    loadSample();
    startDownloadService();

    MpeghPlaybackSettings.loadFromPreferences(
        this); // Function call for loading MPEG-H System Settings
  }

  /** Start the download service if it should be running but it's not currently. */
  @OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
  private void startDownloadService() {
    // Starting the service in the foreground causes notification flicker if there is no scheduled
    // action. Starting it in the background throws an exception if the app is in the background too
    // (e.g. if device screen is locked).
    try {
      DownloadService.start(this, DemoDownloadService.class);
    } catch (IllegalStateException e) {
      DownloadService.startForeground(this, DemoDownloadService.class);
    }
  }

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    MenuInflater inflater = getMenuInflater();
    inflater.inflate(R.menu.sample_chooser_menu, menu);
    preferExtensionDecodersMenuItem = menu.findItem(R.id.prefer_extension_decoders);
    preferExtensionDecodersMenuItem.setVisible(useExtensionRenderers);
    // Start region MPEG-H System Settings: menu item registration
    if (useExtensionRenderers) {
      // Always use the extension decoders if they are available
      preferExtensionDecodersMenuItem.setChecked(true);
    }

    MenuItem mpeghAudioLanguageMenuItem = menu.findItem(R.id.mpegh_audio_language_settings);
    mpeghAudioLanguageMenuItem.setVisible(useExtensionRenderers);
    MenuItem mpeghLabelLanguageMenuItem = menu.findItem(R.id.mpegh_label_language_settings);
    mpeghLabelLanguageMenuItem.setVisible(useExtensionRenderers);
    MenuItem mpeghAccessibilityModeMenuItem = menu.findItem(R.id.mpegh_accessibility_mode_settings);
    mpeghAccessibilityModeMenuItem.setVisible(useExtensionRenderers);
    MenuItem mpeghTargetLevelMenuItem = menu.findItem(R.id.mpegh_target_level_settings);
    mpeghTargetLevelMenuItem.setVisible(useExtensionRenderers);
    MenuItem mpeghDrcMenuItem = menu.findItem(R.id.mpegh_drc_settings);
    mpeghDrcMenuItem.setVisible(useExtensionRenderers);

    MpeghDrcSettings.load(this);

    mpeghAlbumModeMenuItem = menu.findItem(R.id.mpegh_album_mode_settings);
    mpeghAlbumModeMenuItem.setVisible(useExtensionRenderers);
    mpeghAlbumModeMenuItem.setChecked(MpeghDrcSettings.isAlbumMode());

    MenuItem mpeghBoostFactorMenuItem = menu.findItem(R.id.mpegh_boost_factor_settings);
    mpeghBoostFactorMenuItem.setVisible(useExtensionRenderers);
    MenuItem mpeghCompressFactorMenuItem = menu.findItem(R.id.mpegh_compress_factor_settings);
    mpeghCompressFactorMenuItem.setVisible(useExtensionRenderers);
    // End region MPEG-H System Settings: menu item registration

    return true;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    // Start region MPEG-H System Settings: settings dialog
    boolean success;
    if (item.getItemId() == R.id.prefer_extension_decoders) {
      item.setChecked(!item.isChecked());
      return true;
    } else {
      success = showMpeghSettings(item);
    }
    // End region MPEG-H System Settings: settings dialog
    return success;
  }

  @Override
  public void onStart() {
    super.onStart();
    downloadTracker.addListener(this);
    sampleAdapter.notifyDataSetChanged();
  }

  @Override
  public void onStop() {
    downloadTracker.removeListener(this);
    super.onStop();
  }

  @Override
  public void onDownloadsChanged() {
    sampleAdapter.notifyDataSetChanged();
  }

  @Override
  public void onRequestPermissionsResult(
      int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (!notificationPermissionToastShown
        && (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED)) {
      Toast.makeText(
              getApplicationContext(), R.string.post_notification_not_granted, Toast.LENGTH_LONG)
          .show();
      notificationPermissionToastShown = true;
    }
    if (downloadMediaItemWaitingForNotificationPermission != null) {
      // Download with or without permission to post notifications.
      toggleDownload(downloadMediaItemWaitingForNotificationPermission);
      downloadMediaItemWaitingForNotificationPermission = null;
    }
  }

  private void loadSample() {
    checkNotNull(uris);
    SampleListLoader loaderTask = new SampleListLoader();
    loaderTask.execute(uris);
  }

  private void onPlaylistGroups(final List<PlaylistGroup> groups, boolean sawError) {
    if (sawError) {
      Toast.makeText(getApplicationContext(), R.string.sample_list_load_error, Toast.LENGTH_LONG)
          .show();
    }
    sampleAdapter.setPlaylistGroups(groups);

    SharedPreferences preferences = getPreferences(MODE_PRIVATE);
    int groupPosition = preferences.getInt(GROUP_POSITION_PREFERENCE_KEY, /* defValue= */ -1);
    int childPosition = preferences.getInt(CHILD_POSITION_PREFERENCE_KEY, /* defValue= */ -1);
    // Clear the group and child position if either are unset or if either are out of bounds.
    if (groupPosition != -1
        && childPosition != -1
        && groupPosition < groups.size()
        && childPosition < groups.get(groupPosition).playlists.size()) {
      sampleListView.expandGroup(groupPosition); // shouldExpandGroup does not work without this.
      sampleListView.setSelectedChild(groupPosition, childPosition, /* shouldExpandGroup= */ true);
    }
  }

  @Override
  public boolean onChildClick(
      ExpandableListView parent, View view, int groupPosition, int childPosition, long id) {
    // Save the selected item first to be able to restore it if the tested code crashes.
    SharedPreferences.Editor prefEditor = getPreferences(MODE_PRIVATE).edit();
    prefEditor.putInt(GROUP_POSITION_PREFERENCE_KEY, groupPosition);
    prefEditor.putInt(CHILD_POSITION_PREFERENCE_KEY, childPosition);
    prefEditor.apply();

    PlaylistHolder playlistHolder = (PlaylistHolder) view.getTag();
    Intent intent = new Intent(this, PlayerActivity.class);
    intent.putExtra(
        IntentUtil.PREFER_EXTENSION_DECODERS_EXTRA,
        isNonNullAndChecked(preferExtensionDecodersMenuItem));
    IntentUtil.addToIntent(playlistHolder.mediaItems, intent);
    startActivity(intent);
    return true;
  }

  private void onSampleDownloadButtonClicked(PlaylistHolder playlistHolder) {
    int downloadUnsupportedStringId = getDownloadUnsupportedStringId(playlistHolder);
    if (downloadUnsupportedStringId != 0) {
      Toast.makeText(getApplicationContext(), downloadUnsupportedStringId, Toast.LENGTH_LONG)
          .show();
    } else if (!notificationPermissionToastShown
        && Build.VERSION.SDK_INT >= 33
        && checkSelfPermission(Api33.getPostNotificationPermissionString())
            != PackageManager.PERMISSION_GRANTED) {
      downloadMediaItemWaitingForNotificationPermission = playlistHolder.mediaItems.get(0);
      requestPermissions(
          new String[] {Api33.getPostNotificationPermissionString()}, /* requestCode= */ 0);
    } else {
      toggleDownload(playlistHolder.mediaItems.get(0));
    }
  }

  @OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
  private void toggleDownload(MediaItem mediaItem) {
    RenderersFactory renderersFactory =
        DemoUtil.buildRenderersFactory(
            /* context= */ this, isNonNullAndChecked(preferExtensionDecodersMenuItem));
    downloadTracker.toggleDownload(getSupportFragmentManager(), mediaItem, renderersFactory);
  }

  private int getDownloadUnsupportedStringId(PlaylistHolder playlistHolder) {
    if (playlistHolder.mediaItems.size() > 1) {
      return R.string.download_playlist_unsupported;
    }
    MediaItem.LocalConfiguration localConfiguration =
        checkNotNull(playlistHolder.mediaItems.get(0).localConfiguration);
    if (localConfiguration.adsConfiguration != null) {
      return R.string.download_ads_unsupported;
    }
    @Nullable MediaItem.DrmConfiguration drmConfiguration = localConfiguration.drmConfiguration;
    if (drmConfiguration != null && !drmConfiguration.scheme.equals(C.WIDEVINE_UUID)) {
      return R.string.download_only_widevine_drm_supported;
    }
    String scheme = localConfiguration.uri.getScheme();
    if (!("http".equals(scheme) || "https".equals(scheme))) {
      return R.string.download_scheme_unsupported;
    }
    return 0;
  }

  private static boolean isNonNullAndChecked(@Nullable MenuItem menuItem) {
    // Temporary workaround for layouts that do not inflate the options menu.
    return menuItem != null && menuItem.isChecked();
  }

  private final class SampleListLoader {

    private final ExecutorService executorService;

    private boolean sawError;

    public SampleListLoader() {
      executorService = Executors.newSingleThreadExecutor();
    }

    @OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
    public void execute(String... uris) {
      executorService.execute(
          () -> {
            List<PlaylistGroup> result = new ArrayList<>();
            Context context = getApplicationContext();
            DataSource dataSource = DemoUtil.getDataSourceFactory(context).createDataSource();
            for (String uri : uris) {
              DataSpec dataSpec = new DataSpec(Uri.parse(uri));
              InputStream inputStream = new DataSourceInputStream(dataSource, dataSpec);
              try {
                readPlaylistGroups(
                    new JsonReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)),
                    result);
              } catch (Exception e) {
                Log.e(TAG, "Error loading sample list: " + uri, e);
                sawError = true;
              } finally {
                DataSourceUtil.closeQuietly(dataSource);
              }
            }
            new Handler(Looper.getMainLooper())
                .post(
                    () -> {
                      onPlaylistGroups(result, sawError);
                    });
          });
    }

    private void readPlaylistGroups(JsonReader reader, List<PlaylistGroup> groups)
        throws IOException {
      reader.beginArray();
      while (reader.hasNext()) {
        readPlaylistGroup(reader, groups);
      }
      reader.endArray();
    }

    private void readPlaylistGroup(JsonReader reader, List<PlaylistGroup> groups)
        throws IOException {
      String groupName = "";
      ArrayList<PlaylistHolder> playlistHolders = new ArrayList<>();

      reader.beginObject();
      while (reader.hasNext()) {
        String name = reader.nextName();
        switch (name) {
          case "name":
            groupName = reader.nextString();
            break;
          case "samples":
            reader.beginArray();
            while (reader.hasNext()) {
              playlistHolders.add(readEntry(reader, false));
            }
            reader.endArray();
            break;
          case "_comment":
            reader.nextString(); // Ignore.
            break;
          default:
            throw new IOException("Unsupported name: " + name, /* cause= */ null);
        }
      }
      reader.endObject();

      PlaylistGroup group = getGroup(groupName, groups);
      group.playlists.addAll(playlistHolders);
    }

    @OptIn(markerClass = UnstableApi.class) // Setting image duration.
    private PlaylistHolder readEntry(JsonReader reader, boolean insidePlaylist) throws IOException {
      Uri uri = null;
      String extension = null;
      String mimeType = null;
      String title = null;
      ArrayList<PlaylistHolder> children = null;
      Uri subtitleUri = null;
      String subtitleMimeType = null;
      String subtitleLanguage = null;
      UUID drmUuid = null;
      String drmLicenseUri = null;
      ImmutableMap<String, String> drmLicenseRequestHeaders = ImmutableMap.of();
      boolean drmSessionForClearContent = false;
      boolean drmMultiSession = false;
      boolean drmForceDefaultLicenseUri = false;
      MediaItem.ClippingConfiguration.Builder clippingConfiguration =
          new ClippingConfiguration.Builder();

      MediaItem.Builder mediaItem = new MediaItem.Builder();
      reader.beginObject();
      while (reader.hasNext()) {
        String name = reader.nextName();
        switch (name) {
          case "name":
            title = reader.nextString();
            break;
          case "uri":
            uri = Uri.parse(reader.nextString());
            break;
          case "extension":
            extension = reader.nextString();
            break;
          case "mime_type":
            mimeType = reader.nextString();
            break;
          case "clip_start_position_ms":
            clippingConfiguration.setStartPositionMs(reader.nextLong());
            break;
          case "clip_end_position_ms":
            clippingConfiguration.setEndPositionMs(reader.nextLong());
            break;
          case "image_duration_ms":
            mediaItem.setImageDurationMs(reader.nextLong());
            break;
          case "ad_tag_uri":
            mediaItem.setAdsConfiguration(
                new MediaItem.AdsConfiguration.Builder(Uri.parse(reader.nextString())).build());
            break;
          case "drm_scheme":
            drmUuid = Util.getDrmUuid(reader.nextString());
            break;
          case "drm_license_uri":
          case "drm_license_url": // For backward compatibility only.
            drmLicenseUri = reader.nextString();
            break;
          case "drm_key_request_properties":
            Map<String, String> requestHeaders = new HashMap<>();
            reader.beginObject();
            while (reader.hasNext()) {
              requestHeaders.put(reader.nextName(), reader.nextString());
            }
            reader.endObject();
            drmLicenseRequestHeaders = ImmutableMap.copyOf(requestHeaders);
            break;
          case "drm_session_for_clear_content":
            drmSessionForClearContent = reader.nextBoolean();
            break;
          case "drm_multi_session":
            drmMultiSession = reader.nextBoolean();
            break;
          case "drm_force_default_license_uri":
            drmForceDefaultLicenseUri = reader.nextBoolean();
            break;
          case "subtitle_uri":
            subtitleUri = Uri.parse(reader.nextString());
            break;
          case "subtitle_mime_type":
            subtitleMimeType = reader.nextString();
            break;
          case "subtitle_language":
            subtitleLanguage = reader.nextString();
            break;
          case "playlist":
            checkState(!insidePlaylist, "Invalid nesting of playlists");
            children = new ArrayList<>();
            reader.beginArray();
            while (reader.hasNext()) {
              children.add(readEntry(reader, /* insidePlaylist= */ true));
            }
            reader.endArray();
            break;
          default:
            throw new IOException("Unsupported attribute name: " + name, /* cause= */ null);
        }
      }
      reader.endObject();

      if (children != null) {
        List<MediaItem> mediaItems = new ArrayList<>();
        for (int i = 0; i < children.size(); i++) {
          mediaItems.addAll(children.get(i).mediaItems);
        }
        return new PlaylistHolder(title, mediaItems);
      } else {
        if (!TextUtils.isEmpty(mimeType)) {
          checkState(
              TextUtils.isEmpty(extension), "Only one of mime_type or extension should be set");
          mediaItem.setMimeType(mimeType);
        } else {
          mediaItem.setMimeType(
              Util.getAdaptiveMimeTypeForContentType(
                  TextUtils.isEmpty(extension)
                      ? Util.inferContentType(uri)
                      : Util.inferContentTypeForExtension(extension)));
        }
        mediaItem
            .setUri(uri)
            .setMediaMetadata(new MediaMetadata.Builder().setTitle(title).build())
            .setClippingConfiguration(clippingConfiguration.build());
        if (drmUuid != null) {
          mediaItem.setDrmConfiguration(
              new MediaItem.DrmConfiguration.Builder(drmUuid)
                  .setLicenseUri(drmLicenseUri)
                  .setLicenseRequestHeaders(drmLicenseRequestHeaders)
                  .setForceSessionsForAudioAndVideoTracks(drmSessionForClearContent)
                  .setMultiSession(drmMultiSession)
                  .setForceDefaultLicenseUri(drmForceDefaultLicenseUri)
                  .build());
        } else {
          checkState(drmLicenseUri == null, "drm_uuid is required if drm_license_uri is set.");
          checkState(
              drmLicenseRequestHeaders.isEmpty(),
              "drm_uuid is required if drm_key_request_properties is set.");
          checkState(
              !drmSessionForClearContent,
              "drm_uuid is required if drm_session_for_clear_content is set.");
          checkState(!drmMultiSession, "drm_uuid is required if drm_multi_session is set.");
          checkState(
              !drmForceDefaultLicenseUri,
              "drm_uuid is required if drm_force_default_license_uri is set.");
        }
        if (subtitleUri != null) {
          MediaItem.SubtitleConfiguration subtitleConfiguration =
              new MediaItem.SubtitleConfiguration.Builder(subtitleUri)
                  .setMimeType(
                      checkNotNull(
                          subtitleMimeType,
                          "subtitle_mime_type is required if subtitle_uri is set."))
                  .setLanguage(subtitleLanguage)
                  .build();
          mediaItem.setSubtitleConfigurations(ImmutableList.of(subtitleConfiguration));
        }
        return new PlaylistHolder(title, Collections.singletonList(mediaItem.build()));
      }
    }

    private PlaylistGroup getGroup(String groupName, List<PlaylistGroup> groups) {
      for (int i = 0; i < groups.size(); i++) {
        if (Objects.equals(groupName, groups.get(i).title)) {
          return groups.get(i);
        }
      }
      PlaylistGroup group = new PlaylistGroup(groupName);
      groups.add(group);
      return group;
    }
  }

  private final class SampleAdapter extends BaseExpandableListAdapter implements OnClickListener {

    private List<PlaylistGroup> playlistGroups;

    public SampleAdapter() {
      playlistGroups = Collections.emptyList();
    }

    public void setPlaylistGroups(List<PlaylistGroup> playlistGroups) {
      this.playlistGroups = playlistGroups;
      notifyDataSetChanged();
    }

    @Override
    public PlaylistHolder getChild(int groupPosition, int childPosition) {
      return getGroup(groupPosition).playlists.get(childPosition);
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
      return childPosition;
    }

    @Override
    public View getChildView(
        int groupPosition,
        int childPosition,
        boolean isLastChild,
        View convertView,
        ViewGroup parent) {
      View view = convertView;
      if (view == null) {
        view = getLayoutInflater().inflate(R.layout.sample_list_item, parent, false);
        View downloadButton = view.findViewById(R.id.download_button);
        downloadButton.setOnClickListener(this);
        downloadButton.setFocusable(false);
      }
      initializeChildView(view, getChild(groupPosition, childPosition));
      return view;
    }

    @Override
    public int getChildrenCount(int groupPosition) {
      return getGroup(groupPosition).playlists.size();
    }

    @Override
    public PlaylistGroup getGroup(int groupPosition) {
      return playlistGroups.get(groupPosition);
    }

    @Override
    public long getGroupId(int groupPosition) {
      return groupPosition;
    }

    @Override
    public View getGroupView(
        int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
      View view = convertView;
      if (view == null) {
        view =
            getLayoutInflater()
                .inflate(android.R.layout.simple_expandable_list_item_1, parent, false);
      }
      ((TextView) view).setText(getGroup(groupPosition).title);
      return view;
    }

    @Override
    public int getGroupCount() {
      return playlistGroups.size();
    }

    @Override
    public boolean hasStableIds() {
      return false;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
      return true;
    }

    @Override
    public void onClick(View view) {
      onSampleDownloadButtonClicked((PlaylistHolder) view.getTag());
    }

    private void initializeChildView(View view, PlaylistHolder playlistHolder) {
      view.setTag(playlistHolder);
      TextView sampleTitle = view.findViewById(R.id.sample_title);
      sampleTitle.setText(playlistHolder.title);

      boolean canDownload = getDownloadUnsupportedStringId(playlistHolder) == 0;
      boolean isDownloaded =
          canDownload && downloadTracker.isDownloaded(playlistHolder.mediaItems.get(0));
      ImageButton downloadButton = view.findViewById(R.id.download_button);
      downloadButton.setTag(playlistHolder);
      downloadButton.setColorFilter(
          canDownload ? (isDownloaded ? 0xFF42A5F5 : 0xFFBDBDBD) : 0xFF666666);
      downloadButton.setImageResource(
          isDownloaded ? R.drawable.ic_download_done : R.drawable.ic_download);
    }
  }

  private static final class PlaylistHolder {

    public final String title;
    public final List<MediaItem> mediaItems;

    private PlaylistHolder(String title, List<MediaItem> mediaItems) {
      checkArgument(!mediaItems.isEmpty());
      this.title = title;
      this.mediaItems = Collections.unmodifiableList(new ArrayList<>(mediaItems));
    }
  }

  private static final class PlaylistGroup {

    public final String title;
    public final List<PlaylistHolder> playlists;

    public PlaylistGroup(String title) {
      this.title = title;
      this.playlists = new ArrayList<>();
    }
  }

  @RequiresApi(33)
  private static class Api33 {

    public static String getPostNotificationPermissionString() {
      return Manifest.permission.POST_NOTIFICATIONS;
    }
  }

  // Start region MPEG-H System Settings: settings dialog
  /**
   * Displays the MPEG-H System Settings in the menu of the SampleChooserActivity.
   *
   * @param item MenuItem
   * @return Boolean value stating that the MPEG-H System Settings could be successfully displayed
   */
  private boolean showMpeghSettings(MenuItem item) {
    int itemId = item.getItemId();
    if (itemId == R.id.mpegh_audio_language_settings) {
      showAudioLanguageSettings();
    } else if (itemId == R.id.mpegh_label_language_settings) {
      showLabelLanguageSettings();
    } else if (itemId == R.id.mpegh_accessibility_mode_settings) {
      showAccessibilityModeSettings();
    } else if (itemId == R.id.mpegh_target_level_settings) {
      showTargetLevelSettings();
    } else if (itemId == R.id.mpegh_drc_settings) {
      showDrcEffectSettings();
    } else if (itemId == R.id.mpegh_album_mode_settings) {
      toggleAlbumModeSetting(item);
    } else if (itemId == R.id.mpegh_boost_factor_settings) {
      showBoostFactorSettings();
    } else if (itemId == R.id.mpegh_compress_factor_settings) {
      showCompressFactorSettings();
    } else if (itemId == R.id.mpegh_webview_scaling_factor_settings) {
      showWebviewScalingFactorSettings();
    } else if (itemId == R.id.mpegh_reset_persistency_cache) {
      showResetPersistencyCacheDialog();
    } else if (itemId == R.id.mpegh_settings_reset) {
      showResetMpeghSettingsDialog();
    } else {
      return false;
    }
    return true;
  }

  /** Displays a single-choice dialog for selecting the preferred MPEG-H audio language. */
  private void showAudioLanguageSettings() {
    List<String> choiceList = new ArrayList<>();
    List<Integer> choiceIds = new ArrayList<>();
    for (MpeghAudioLanguage audioLanguage : MpeghAudioLanguage.values()) {
      choiceList.add(audioLanguage.getLocalizedString(this));
      choiceIds.add(audioLanguage.getID());
    }
    showChoiceDialog(
        R.string.mpegh_audio_language_settings,
        choiceList,
        choiceIds,
        MpeghPlaybackSettings.PREF_AUDIO_LANGUAGE,
        MpeghPlaybackSettings.getAudioLanguage().getID());
  }

  /**
   * Displays a single-choice dialog for selecting the preferred MPEG-H label/interface language.
   */
  private void showLabelLanguageSettings() {
    List<String> choiceList = new ArrayList<>();
    List<Integer> choiceIds = new ArrayList<>();
    for (MpeghLabelLanguage labelLanguage : MpeghLabelLanguage.values()) {
      choiceList.add(labelLanguage.getLocalizedString(this));
      choiceIds.add(labelLanguage.getID());
    }
    showChoiceDialog(
        R.string.mpegh_label_language_settings,
        choiceList,
        choiceIds,
        MpeghPlaybackSettings.PREF_LABEL_LANGUAGE,
        MpeghPlaybackSettings.getLabelLanguage().getID());
  }

  /** Displays a single-choice dialog for selecting the MPEG-H accessibility mode. */
  private void showAccessibilityModeSettings() {
    List<String> choiceList = new ArrayList<>();
    List<Integer> choiceIds = new ArrayList<>();
    for (MpeghAccessibilityMode accessibilityMode : MpeghAccessibilityMode.values()) {
      choiceList.add(accessibilityMode.getLocalizedString(this));
      choiceIds.add(accessibilityMode.getID());
    }
    showChoiceDialog(
        R.string.mpegh_accessibility_mode_settings,
        choiceList,
        choiceIds,
        MpeghPlaybackSettings.PREF_ACCESSIBILITY_MODE,
        MpeghPlaybackSettings.getAccessibilityMode().getID());
  }

  /** Displays a single-choice dialog for selecting the MPEG-H DRC target device/level. */
  private void showTargetLevelSettings() {
    // Refreshes MpeghDrcSettings.targetDevice: the seek-bar/choice dialogs in this class write
    // straight to SharedPreferences on OK without updating the in-memory MpeghDrcSettings fields,
    // so this reload (not the argument passed below) is what makes preferenceDefValue reflect any
    // change made earlier in the same session rather than a stale value from process start.
    MpeghDrcSettings.load(this);
    List<String> choiceList = new ArrayList<>();
    List<Integer> choiceIds = new ArrayList<>();
    for (MpeghDrcSettings.TargetDevice targetDevice : MpeghDrcSettings.TargetDevice.values()) {
      choiceList.add(targetDevice.getLocalizedString(this));
      choiceIds.add(targetDevice.getID());
    }
    showChoiceDialog(
        R.string.mpegh_target_level_settings,
        choiceList,
        choiceIds,
        getString(R.string.preferences_mpegh_target_device),
        MpeghDrcSettings.getTargetDevice().getID());
  }

  /** Displays a single-choice dialog for selecting the MPEG-H DRC effect. */
  private void showDrcEffectSettings() {
    // See the comment on the equivalent MpeghDrcSettings.load() call in showTargetLevelSettings().
    MpeghDrcSettings.load(this);
    List<String> choiceList = new ArrayList<>();
    List<Integer> choiceIds = new ArrayList<>();
    for (MpeghDrcSettings.EffectType drcEffectId : MpeghDrcSettings.EffectType.values()) {
      choiceList.add(drcEffectId.getLocalizedString(this));
      choiceIds.add(drcEffectId.getID());
    }
    showChoiceDialog(
        R.string.mpegh_drc_settings,
        choiceList,
        choiceIds,
        getString(R.string.preferences_mpegh_drc_effect),
        MpeghDrcSettings.getEffectType().getID());
  }

  /**
   * Shows a single-choice dialog for a setting backed by an id-valued {@code int} preference,
   * writing the selected choice's id to SharedPreferences when the user confirms.
   *
   * @param titleId Resource id of the dialog title
   * @param choiceList Display strings for each choice, in the same order as {@code choiceIds}
   * @param choiceIds {@code choiceIds.get(i)} is the id persisted to SharedPreferences for {@code
   *     choiceList.get(i)}; not necessarily equal to {@code i} (see the field comment below)
   * @param prefName SharedPreferences key to read the current selection from and write the new one
   *     to
   * @param preferenceDefValue Default id to use if {@code prefName} has no stored value yet
   */
  private void showChoiceDialog(
      int titleId,
      List<String> choiceList,
      List<Integer> choiceIds,
      String prefName,
      int preferenceDefValue) {
    AlertDialog.Builder builder = new AlertDialog.Builder(this);
    builder.setTitle(titleId);

    SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);

    // SharedPreferences stores an id (see choiceIds), not a position in choiceList. Map the
    // persisted id to its current position for the dialog's initial selection, and map the
    // selected position back to an id when saving, so both directions agree regardless of how
    // choiceIds happens to be ordered.
    int persistedId = sharedPref.getInt(prefName, preferenceDefValue);
    int selectedIndex = choiceIds.indexOf(persistedId);
    // Single-element array so the value can be mutated from the setSingleChoiceItems lambda
    // below while staying local to this dialog invocation.
    int[] tmpSelectedItem = {selectedIndex >= 0 ? selectedIndex : 0};

    CharSequence[] choice = choiceList.toArray(new CharSequence[choiceList.size()]);
    builder.setSingleChoiceItems(
        choice, tmpSelectedItem[0], (dialog, which) -> tmpSelectedItem[0] = which);

    builder.setPositiveButton(
        R.string.ok,
        (dialog, id) -> {
          // User clicked OK button
          SharedPreferences.Editor editor = sharedPref.edit();
          editor.putInt(prefName, choiceIds.get(tmpSelectedItem[0]));
          editor.commit();
        });
    builder.setNegativeButton(
        R.string.cancel,
        (dialog, id) -> {
          // User canceled the dialog
        });
    AlertDialog dialog = builder.create();
    dialog.show();
  }

  /**
   * Toggles the MPEG-H album mode setting and updates the menu item's checked state to match.
   *
   * @param item MenuItem representing the album mode setting
   */
  private void toggleAlbumModeSetting(MenuItem item) {
    SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(this).edit();
    editor.putBoolean(getString(R.string.preferences_mpegh_album_mode), !item.isChecked());
    editor.commit();
    item.setChecked(!item.isChecked());
  }

  /** Displays a SeekBar dialog for adjusting the MPEG-H DRC boost factor. */
  private void showBoostFactorSettings() {
    MpeghDrcSettings.load(this);
    showSeekBarDialog(
        getString(R.string.mpegh_set_boost_factor_settings_dlg_msg),
        DRC_FACTOR_SEEKBAR_MIN,
        DRC_FACTOR_SEEKBAR_MAX,
        DRC_FACTOR_SEEKBAR_SCALE,
        getString(R.string.preferences_mpegh_boost_factor),
        MpeghDrcSettings.getBoostFactor());
  }

  /** Displays a SeekBar dialog for adjusting the MPEG-H DRC compress factor. */
  private void showCompressFactorSettings() {
    MpeghDrcSettings.load(this);
    showSeekBarDialog(
        getString(R.string.mpegh_set_compress_factor_settings_dlg_msg),
        DRC_FACTOR_SEEKBAR_MIN,
        DRC_FACTOR_SEEKBAR_MAX,
        DRC_FACTOR_SEEKBAR_SCALE,
        getString(R.string.preferences_mpegh_compress_factor),
        MpeghDrcSettings.getCompressFactor());
  }

  /** Displays a SeekBar dialog for adjusting the MPEG-H UI WebView scaling factor. */
  private void showWebviewScalingFactorSettings() {
    SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
    showSeekBarDialog(
        getString(R.string.mpegh_adjust_webview_scaling_factor_settings_dlg_msg),
        WEBVIEW_SCALING_FACTOR_SEEKBAR_MIN,
        WEBVIEW_SCALING_FACTOR_SEEKBAR_MAX,
        WEBVIEW_SCALING_FACTOR_SEEKBAR_SCALE,
        MpeghPlaybackSettings.PREF_WEBVIEW_SCALING_FACTOR,
        sharedPref.getFloat(
            MpeghPlaybackSettings.PREF_WEBVIEW_SCALING_FACTOR,
            MpeghPlaybackSettings.getWebViewScalingFactor()));
  }

  /** Displays a confirmation dialog to clear the MPEG-H UI persistence cache. */
  private void showResetPersistencyCacheDialog() {
    AlertDialog.Builder resetDlgBuilder = new AlertDialog.Builder(this);
    resetDlgBuilder.setMessage(getString(R.string.mpegh_reset_persistency_cache_dlg_msg));
    resetDlgBuilder.setPositiveButton(
        getString(R.string.ok), (dialog, which) -> MpeghPlaybackSettings.clearPersistency());
    resetDlgBuilder.setNegativeButton(getString(R.string.cancel), null);
    AlertDialog resetDlg = resetDlgBuilder.create();
    resetDlg.show();
  }

  /** Displays a confirmation dialog to reset all MPEG-H settings to their default values. */
  private void showResetMpeghSettingsDialog() {
    AlertDialog.Builder resetDlgBuilder = new AlertDialog.Builder(this);
    resetDlgBuilder.setMessage(getString(R.string.mpegh_reset_settings_dlg_msg));
    resetDlgBuilder.setPositiveButton(
        getString(R.string.ok),
        (dialog, which) -> {
          MpeghPlaybackSettings.resetMpeghSettings(this);
          mpeghAlbumModeMenuItem.setChecked(MpeghDrcSettings.isAlbumMode());
        });
    resetDlgBuilder.setNegativeButton(getString(R.string.cancel), null);
    AlertDialog resetDlg = resetDlgBuilder.create();
    resetDlg.show();
  }

  /**
   * Shows a dialog with a SeekBar for adjusting a float preference value, writing the result to
   * SharedPreferences when the user confirms.
   *
   * @param message Dialog message describing the setting being adjusted
   * @param min Minimum SeekBar progress value
   * @param max Maximum SeekBar progress value
   * @param scale Divisor used to convert between the SeekBar's integer progress and the stored
   *     float value (i.e. {@code progress = value * scale})
   * @param prefKey SharedPreferences key to write the resulting value to
   * @param currentValue Current value of the preference, used as the SeekBar's initial position
   */
  private void showSeekBarDialog(
      String message, int min, int max, float scale, String prefKey, float currentValue) {
    AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(this);
    dlgBuilder.setMessage(message);

    SeekBar seekBar = new SeekBar(this);
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      seekBar.setMin(min);
    }
    seekBar.setMax(max);
    seekBar.setProgress(Math.round(currentValue * scale));
    dlgBuilder.setView(seekBar);

    dlgBuilder.setPositiveButton(
        getString(R.string.ok),
        (dialog, which) -> {
          float value = seekBar.getProgress() / scale;
          SharedPreferences.Editor editor =
              PreferenceManager.getDefaultSharedPreferences(this).edit();
          editor.putFloat(prefKey, value);
          editor.commit();
        });

    dlgBuilder.setNegativeButton(getString(R.string.cancel), null);

    AlertDialog dlg = dlgBuilder.create();
    dlg.show();
  }
  // End region MPEG-H System Settings: settings dialog
}
