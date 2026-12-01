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
package androidx.media3.demo.mpegh.mpeghui;

import android.util.Log;
import androidx.annotation.Nullable;
import java.io.IOException;
import java.io.StringReader;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/**
 * Converts MPEG-H UI actions to and from the XML "ActionEvent" wire format used by the MPEG-H UI
 * WebView.
 */
public class MpeghXmlConverter {

  private static final String TAG = MpeghXmlConverter.class.getSimpleName();

  private static final float UI_MANAGER_VERSION = 11.1f;

  /** Identifies the kind of action carried by an MPEG-H UI {@link ActionEvent}. */
  public enum UI_EVENT_TYPE {
    DRC_SELECTED(10),
    DRC_BOOST(11),
    DRC_COMPRESS(12),
    TARGET_LOUDNESS(20),
    ALBUM_MODE(21),
    ACCESSIBILITY_PREFERENCE(31),
    AUDIO_LANGUAGE_SELECTED(70),
    INTERFACE_LANGUAGE_SELECTED(71);

    public final int mValue;

    /**
     * Represents the constructor of the enumeration UI_EVENT_TYPE.
     *
     * @param value Integer value containing the id of UI_EVENT_TYPE
     */
    UI_EVENT_TYPE(int value) {
      mValue = value;
    }

    /**
     * Returns the value of the UI_EVENT_TYPE.
     *
     * @return Integer value of the UI_EVENT_TYPE
     */
    public int getValue() {
      return mValue;
    }
  }

  /** A parsed MPEG-H UI action event, as produced by {@link #parseActionEvent}. */
  public static class ActionEvent {
    public String uuid = "";
    public String version = "";
    public int actionType;
    public int paramInt;
    public float paramFloat;
    public String paramText = "";
    public boolean paramBool;
  }

  private static final String GENERAL_UUID = "00000000-0000-0000-0000-000000000000";

  private static final int MAX_XML_EVENT_SIZE = 500;

  /**
   * Generates a general XML event.
   *
   * @param event_type UI_EVENT_TYPE
   * @param priority Integer value containing the priority of the XML event
   * @param val Object containing the value of the XML event
   * @return String containing the requested general ActionEvent
   */
  public static String generateGeneralXmlEvent(UI_EVENT_TYPE event_type, int priority, Object val) {
    StringBuilder stringBuilder = new StringBuilder(MAX_XML_EVENT_SIZE);
    stringBuilder.append("<ActionEvent version=\"").append(UI_MANAGER_VERSION).append("\"");
    stringBuilder.append(" uuid=\"").append(GENERAL_UUID).append("\"");
    stringBuilder.append(" actionType=\"").append(event_type.mValue).append("\"");
    switch (event_type) {
      case AUDIO_LANGUAGE_SELECTED:
      case INTERFACE_LANGUAGE_SELECTED:
        if (!(val instanceof String)) {
          logUnexpectedValueType(event_type, "String", val);
          break;
        }
        stringBuilder.append(" paramText=\"").append(escapeXmlAttribute((String) val)).append("\"");
        stringBuilder.append(" paramInt=\"").append(priority).append("\"");
        break;
      case TARGET_LOUDNESS:
      case DRC_BOOST:
      case DRC_COMPRESS:
        if (!(val instanceof Float)) {
          logUnexpectedValueType(event_type, "Float", val);
          break;
        }
        stringBuilder.append(" paramFloat=\"").append((float) val).append("\"");
        break;
      case DRC_SELECTED:
      case ACCESSIBILITY_PREFERENCE:
        if (!(val instanceof Integer)) {
          logUnexpectedValueType(event_type, "Integer", val);
          break;
        }
        stringBuilder.append(" paramInt=\"").append((int) val).append("\"");
        break;
      case ALBUM_MODE:
        if (!(val instanceof Boolean)) {
          logUnexpectedValueType(event_type, "Boolean", val);
          break;
        }
        stringBuilder.append(" paramBool=\"").append((boolean) val).append("\"");
        break;
      default:
        Log.w(TAG, "generateGeneralXmlEvent: no parameter mapping for event type " + event_type);
        break;
    }
    stringBuilder.append(" />");
    return stringBuilder.toString();
  }

  /**
   * Escapes the characters in a String that has to be escaped when used inside an XML attribute
   * value.
   *
   * @param value String value to escape
   * @return Escaped String, safe to place inside a double-quoted XML attribute value
   */
  private static String escapeXmlAttribute(String value) {
    return value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;");
  }

  /**
   * Logs that {@code val} did not have the type expected for {@code event_type}, e.g. a caller
   * passing a boxed {@code Integer} where a {@code Boolean} was required.
   *
   * @param event_type UI_EVENT_TYPE the value was expected to match
   * @param expectedType Name of the expected value type
   * @param val Actual value that was passed in
   */
  private static void logUnexpectedValueType(
      UI_EVENT_TYPE event_type, String expectedType, Object val) {
    Log.w(
        TAG,
        "generateGeneralXmlEvent: expected a "
            + expectedType
            + " value for event type "
            + event_type
            + ", got "
            + val.getClass().getSimpleName());
  }

  /**
   * Parses an ActionEvent.
   *
   * @param actionEventXml String value containing the ActionEvent
   * @throws XmlPullParserException XmlPullParserException
   * @throws IOException IOException
   */
  @Nullable
  public static ActionEvent parseActionEvent(String actionEventXml)
      throws XmlPullParserException, IOException {
    XmlPullParser xmlPullParser = XmlPullParserFactory.newInstance().newPullParser();
    try {
      xmlPullParser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false);
    } catch (XmlPullParserException e) {
      // This parser implementation doesn't support toggling the feature, which means it
      // doesn't support DOCTYPE/entity processing in the first place; nothing to disable.
    }
    xmlPullParser.setInput(new StringReader(actionEventXml));

    int eventType = xmlPullParser.getEventType();
    while (eventType != XmlPullParser.END_DOCUMENT) {
      if (eventType == XmlPullParser.START_TAG) {
        if (xmlPullParser.getName().equals("ActionEvent")) {
          ActionEvent actionEvent = new ActionEvent();
          // parse the uuid
          String uuid = xmlPullParser.getAttributeValue(null, "uuid");
          if (uuid != null) {
            actionEvent.uuid = uuid;
          }
          // parse version
          String version = xmlPullParser.getAttributeValue(null, "version");
          if (version != null) {
            actionEvent.version = version;
          }
          // parse actionType
          String actionType = xmlPullParser.getAttributeValue(null, "actionType");
          if (actionType == null) {
            throw new XmlPullParserException(
                "Missing required \"actionType\" attribute in ActionEvent XML");
          }
          actionEvent.actionType = Integer.parseInt(actionType);
          // parse actionEvent parameters
          String paramInt = xmlPullParser.getAttributeValue(null, "paramInt");
          if (paramInt != null) {
            actionEvent.paramInt = Integer.parseInt(paramInt);
          }
          String paramFloat = xmlPullParser.getAttributeValue(null, "paramFloat");
          if (paramFloat != null) {
            actionEvent.paramFloat = Float.parseFloat(paramFloat);
          }
          String paramText = xmlPullParser.getAttributeValue(null, "paramText");
          if (paramText != null) {
            actionEvent.paramText = paramText;
          }
          String paramBool = xmlPullParser.getAttributeValue(null, "paramBool");
          if (paramBool != null) {
            actionEvent.paramBool = Boolean.parseBoolean(paramBool);
          }
          return actionEvent;
        }
      }
      eventType = xmlPullParser.next();
    }
    return null;
  }
}
