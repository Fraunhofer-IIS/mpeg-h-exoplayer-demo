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
package androidx.media3.demo.mpegh.common;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.media3.demo.mpegh.R;
import androidx.preference.PreferenceManager;

/**
 * Stores the MPEG-H dynamic range control (DRC) settings and persists them to {@link
 * SharedPreferences}.
 */
public class MpeghDrcSettings {

  /**
   * The playback device MPEG-H DRC is being tuned for, which determines which default {@link
   * EffectType} applies:
   *
   * <pre>
   * ----------------------------------------------------------------------------------
   * Mobile      | TV          | AVR         | Decoder Default
   * ----------------------------------------------------------------------------------
   * Limited     | General     | General     | "none" (default)
   * </pre>
   */
  public enum TargetDevice {
    AVR(0, R.string.TargetDevice_AVR, -31.0f),
    TV(1, R.string.TargetDevice_TV, -24.0f),
    MOBILE(2, R.string.TargetDevice_Mobile, -16.0f),
    DEFAULT(3, R.string.TargetDevice_Default, -128.0f);

    private final int mId;
    private final int mResId;
    private final float mValue;

    /**
     * Represents the constructor of the enumeration TargetDevice.
     *
     * @param id Integer value containing the id of the TargetDevice
     * @param resId Integer value containing the resource id of the TargetDevice
     * @param value Integer value containing the value of the TargetDevice
     */
    TargetDevice(int id, int resId, float value) {
      mId = id;
      mResId = resId;
      mValue = value;
    }

    /**
     * Returns the id of the TargetDevice.
     *
     * @return Integer value containing the id of the TargetDevice
     */
    public int getID() {
      return mId;
    }

    /**
     * Returns the localized string of the TargetDevice.
     *
     * @param context Context
     * @return String value containing the localized string of the TargetDevice
     */
    public String getLocalizedString(Context context) {
      return context.getResources().getString(mResId);
    }

    /**
     * Returns the value of the TargetDevice.
     *
     * @return Float value containing the value of the TargetDevice
     */
    public float getValue() {
      return mValue;
    }
  }

  /**
   * The MPEG-H DRC effect (loudness/dynamic-range compression preset) to apply, restricted per
   * {@link TargetDevice} as follows:
   *
   * <pre>
   * ----------------------------------------------------------------------------------
   * Mobile      | TV          | AVR         | Decoder Default
   * ----------------------------------------------------------------------------------
   * Noisy       | Noisy       | Noisy       | Noisy
   * Limited     | -           | -           | -
   * -           | Late Night  | Late Night  | Late Night
   * -           | General     | General     | General
   * -           | DRC off     | DRC off     | DRC off
   * DRC default | DRC default | DRC default | DRC default
   * ----------------------------------------------------------------------------------
   * for passthrough mode!
   * May fall back to "General" or "Limited", resp., for non passthrough mode
   * ----------------------------------------------------------------------------------
   * </pre>
   */
  public enum EffectType {
    DEFAULT(0, R.string.DRCEffect_Default, -2),
    OFF(1, R.string.DRCEffect_Off, -1),
    NONE(2, R.string.DRCEffect_None, 0),
    NIGHT(3, R.string.DRCEffect_LateNight, 1),
    NOISY(4, R.string.DRCEffect_Noisy, 2),
    LIMITED(5, R.string.DRCEffect_LimitedPlaybackRange, 3),
    LOW(6, R.string.DRCEffect_LowPlaybackLevel, 4),
    DIALOG(7, R.string.DRCEffect_Dialog, 5),
    GENERAL(8, R.string.DRCEffect_General, 6);

    private final int mId;
    private final int mResId;
    private final int mValue;

    /**
     * Represents the constructor of the enumeration EffectType.
     *
     * @param id Integer value containing the id of the EffectType
     * @param resId Integer value containing the resource id of the EffectType
     * @param value Integer value containing the value of the EffectType
     */
    EffectType(int id, int resId, int value) {
      mId = id;
      mResId = resId;
      mValue = value;
    }

    /**
     * Returns the id of the EffectType.
     *
     * @return Integer value containing the id of the EffectType
     */
    public int getID() {
      return mId;
    }

    /**
     * Returns the localized string of the EffectType.
     *
     * @param context Context
     * @return String value containing the localized string of the EffectType
     */
    public String getLocalizedString(Context context) {
      return context.getResources().getString(mResId);
    }

    /**
     * Returns the value of the EffectType.
     *
     * @return Integer value containing the value of the EffectType
     */
    public int getValue() {
      return mValue;
    }
  }

  private static final TargetDevice DEFAULT_TARGETDEVICE = TargetDevice.MOBILE;
  private static volatile TargetDevice targetDevice = DEFAULT_TARGETDEVICE;
  private static final EffectType DEFAULT_EFFECTTYPE = EffectType.LIMITED;
  private static volatile EffectType effectType = DEFAULT_EFFECTTYPE;
  private static final boolean DEFAULT_ALBUM_MODE = false;
  private static volatile boolean albumMode = DEFAULT_ALBUM_MODE;
  private static final float DEFAULT_BOOST_FACTOR = 1.0f;
  private static volatile float boostFactor = DEFAULT_BOOST_FACTOR;
  private static final float DEFAULT_COMPRESS_FACTOR = 1.0f;
  private static volatile float compressFactor = DEFAULT_COMPRESS_FACTOR;

  /**
   * Sets the preferred TargetDevice.
   *
   * @param targetDevice TargetDevice
   */
  public static void setTargetDevice(TargetDevice targetDevice) {
    MpeghDrcSettings.targetDevice = targetDevice;
  }

  /**
   * Returns the preferred TargetDevice.
   *
   * @return TargetDevice
   */
  public static TargetDevice getTargetDevice() {
    return targetDevice;
  }

  /**
   * Sets the preferred EffectType.
   *
   * @param effectType EffectType
   */
  public static void setEffectType(EffectType effectType) {
    MpeghDrcSettings.effectType = effectType;
  }

  /**
   * Returns the preferred EffectType.
   *
   * @return EffectType
   */
  public static EffectType getEffectType() {
    return effectType;
  }

  /**
   * Sets the preferred album mode.
   *
   * @param albumMode Boolean value containing the preferred album mode
   */
  public static void setAlbumMode(boolean albumMode) {
    MpeghDrcSettings.albumMode = albumMode;
  }

  /**
   * Returns the preferred album mode.
   *
   * @return Boolean value containing the preferred album mode
   */
  public static boolean isAlbumMode() {
    return albumMode;
  }

  /**
   * Sets the preferred DRC boost factor.
   *
   * @param boostFactor Float value containing the preferred DRC boost factor
   */
  public static void setBoostFactor(float boostFactor) {
    MpeghDrcSettings.boostFactor = boostFactor;
  }

  /**
   * Returns the preferred DRC boost factor.
   *
   * @return Float value containing the preferred DRC boost factor
   */
  public static float getBoostFactor() {
    return boostFactor;
  }

  /**
   * Sets the preferred DRC compress factor.
   *
   * @param compressFactor Float value containing the preferred DRC compress factor
   */
  public static void setCompressFactor(float compressFactor) {
    MpeghDrcSettings.compressFactor = compressFactor;
  }

  /**
   * Returns the preferred DRC compress factor.
   *
   * @return Float value containing the preferred DRC compress factor
   */
  public static float getCompressFactor() {
    return compressFactor;
  }

  /**
   * Retrieves the DRC related MPEG-H settings from the default SharedPreferences.
   *
   * @param context Context
   */
  public static void load(Context context) {
    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
    load(context, prefs);
  }

  /**
   * Retrieves the DRC related MPEG-H settings from the provided SharedPreferences.
   *
   * @param context Context
   * @param prefs SharedPreferences
   */
  public static void load(Context context, SharedPreferences prefs) {
    // MPEG-H Settings: MPEG-H Target Device
    // Looked up by id (not by fromOrdinal/declaration position): id is what's actually stored in
    // SharedPreferences (see reset() below), and only coincides with ordinal as long as no
    // constant's relative position in the enum ever changes.
    int mpeghTargetDeviceId =
        prefs.getInt(
            context.getString(R.string.preferences_mpegh_target_device),
            MpeghDrcSettings.DEFAULT_TARGETDEVICE.getID());
    TargetDevice[] targetDevices = TargetDevice.values();
    TargetDevice matchedTargetDevice =
        EnumUtil.findById(targetDevices, mpeghTargetDeviceId, TargetDevice::getID);
    setTargetDevice(matchedTargetDevice != null ? matchedTargetDevice : targetDevices[0]);

    // MPEG-H Settings: MPEG-H DRC Effect
    int mpeghDrcEffectId =
        prefs.getInt(
            context.getString(R.string.preferences_mpegh_drc_effect),
            MpeghDrcSettings.DEFAULT_EFFECTTYPE.getID());
    EffectType matchedEffectType =
        EnumUtil.findById(EffectType.values(), mpeghDrcEffectId, EffectType::getID);
    setEffectType(
        matchedEffectType != null ? matchedEffectType : MpeghDrcSettings.DEFAULT_EFFECTTYPE);

    // MPEG-H Settings: MPEG-H Album Mode
    setAlbumMode(
        prefs.getBoolean(
            context.getString(R.string.preferences_mpegh_album_mode),
            MpeghDrcSettings.DEFAULT_ALBUM_MODE));

    // MPEG-H Settings: MPEG-H Boost Factor
    setBoostFactor(
        prefs.getFloat(
            context.getString(R.string.preferences_mpegh_boost_factor),
            MpeghDrcSettings.DEFAULT_BOOST_FACTOR));

    // MPEG-H Settings: MPEG-H Compress Factor
    setCompressFactor(
        prefs.getFloat(
            context.getString(R.string.preferences_mpegh_compress_factor),
            MpeghDrcSettings.DEFAULT_COMPRESS_FACTOR));
  }

  /**
   * Sets the DRC related MPEG-H Settings, which are saved in the default SharedPreferences, to
   * their default values.
   *
   * @param context Context
   */
  public static void reset(Context context) {
    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
    SharedPreferences.Editor editor = prefs.edit();

    reset(context, editor);

    editor.commit();
  }

  /**
   * Sets the DRC related MPEG-H Settings, which are saved in the provided SharedPreferences, to
   * their default values.
   *
   * @param context Context
   * @param editor SharedPreferences.Editor
   */
  public static void reset(Context context, SharedPreferences.Editor editor) {
    setTargetDevice(MpeghDrcSettings.DEFAULT_TARGETDEVICE);
    setEffectType(MpeghDrcSettings.DEFAULT_EFFECTTYPE);
    setAlbumMode(MpeghDrcSettings.DEFAULT_ALBUM_MODE);
    setBoostFactor(MpeghDrcSettings.DEFAULT_BOOST_FACTOR);
    setCompressFactor(MpeghDrcSettings.DEFAULT_COMPRESS_FACTOR);
    // MPEG-H Target Device
    editor.putInt(
        context.getString(R.string.preferences_mpegh_target_device), DEFAULT_TARGETDEVICE.getID());

    // MPEG-H DRC Effect
    editor.putInt(
        context.getString(R.string.preferences_mpegh_drc_effect), DEFAULT_EFFECTTYPE.getID());

    // MPEG-H Album Mode
    editor.putBoolean(context.getString(R.string.preferences_mpegh_album_mode), DEFAULT_ALBUM_MODE);

    // MPEG-H Boost Factor
    editor.putFloat(
        context.getString(R.string.preferences_mpegh_boost_factor), DEFAULT_BOOST_FACTOR);

    // MPEG-H Compress Factor
    editor.putFloat(
        context.getString(R.string.preferences_mpegh_compress_factor), DEFAULT_COMPRESS_FACTOR);
  }
}
