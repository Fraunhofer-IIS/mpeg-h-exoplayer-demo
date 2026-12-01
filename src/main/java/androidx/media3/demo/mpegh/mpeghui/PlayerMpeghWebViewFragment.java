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

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.media3.demo.mpegh.R;
import androidx.media3.demo.mpegh.common.MpeghAudioLanguage;
import androidx.media3.demo.mpegh.common.MpeghPlaybackSettings;
import androidx.preference.PreferenceManager;
import androidx.webkit.WebViewAssetLoader;
import java.io.IOException;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParserException;

/** A {@link Fragment} that hosts the MPEG-H UI overlay inside a {@link WebView}. */
public class PlayerMpeghWebViewFragment extends Fragment {
  private static final String TAG = PlayerMpeghWebViewFragment.class.getSimpleName();

  private TextView textView;
  private WebView webView;
  private String osdXml = null;
  private boolean pageLoaded = false;
  private boolean webViewInitialized = false;

  private MpeghUiCommandListener mUiListener;

  // Start region MPEG-H Browser UI: JavaScript interface
  /** Listener notified of commands sent by the MPEG-H UI WebView. */
  public interface MpeghUiCommandListener {
    /**
     * Called when the MPEG-H UI WebView sends a command.
     *
     * @param command String value containing the command
     */
    void onMpeghCommand(String command);
  }

  // End region MPEG-H Browser UI: JavaScript interface

  /**
   * Called to have the fragment instantiate its user interface view.
   *
   * @param inflater The LayoutInflater object to inflate any views in the fragment
   * @param container Parent view that the fragment's UI should be attached to
   * @param savedInstanceState The last saved instance state of the fragment, or null if this is a
   *     freshly created fragment
   * @return View for the fragment's UI
   */
  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    View view = inflater.inflate(R.layout.fragment_player_mpegh_webview, container, false);

    final WebViewAssetLoader assetLoader =
        new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(requireContext()))
            .build();

    final WebViewClient webViewClientLocal =
        new WebViewClient() {
          /**
           * Notifies the host application of a resource request and allow the application to return
           * the data.
           *
           * @param view WebView that is initiating the callback
           * @param request WebResourceRequest containing the details of the request.
           */
          @Override
          public WebResourceResponse shouldInterceptRequest(
              WebView view, WebResourceRequest request) {
            return assetLoader.shouldInterceptRequest(request.getUrl());
          }

          /**
           * Notifies the host application that a page has finished loading.
           *
           * @param webView WebView that is initiating the callback
           * @param url String value containing the URL of the page
           */
          @Override
          public void onPageFinished(WebView webView, String url) {
            if (osdXml != null && !webViewInitialized) {
              loadWebViewElements();
            }
            pageLoaded = true;
          }

          /**
           * Reports a web resource loading error to the host application.
           *
           * @param view WebView that is initiating the callback
           * @param request WebResourceRequest (originating request)
           * @param error WebResourceError containing information about the error occurred
           */
          @Override
          public void onReceivedError(
              WebView view, WebResourceRequest request, WebResourceError error) {
            CharSequence description = error != null ? error.getDescription() : null;
            showWebviewError(request, description != null ? description.toString() : "");
          }
        };

    textView = view.findViewById(R.id.text_view_error_msg);
    textView.setVisibility(View.GONE);

    // Start region MPEG-H Browser UI: WebView setup
    webView = view.findViewById(R.id.mpegh_webview);

    webView.setWebViewClient(webViewClientLocal);

    webView.setPadding(10, 10, 10, 10);
    webView.setBackgroundColor(Color.TRANSPARENT);
    webView.setLayerType(WebView.LAYER_TYPE_SOFTWARE, null);

    WebSettings settings = webView.getSettings();
    settings.setJavaScriptEnabled(true);
    settings.setJavaScriptCanOpenWindowsAutomatically(true);
    settings.setDomStorageEnabled(true);

    settings.setUseWideViewPort(true);
    settings.setLoadWithOverviewMode(true);

    settings.setBuiltInZoomControls(false);
    settings.setDisplayZoomControls(false);

    webView.addJavascriptInterface(this, "Android");

    webView.loadUrl(getString(R.string.application_webview_url));
    webView.requestFocus();
    // End region MPEG-H Browser UI: WebView setup

    return view;
  }

  /**
   * Called when the fragment is no longer resumed. Pauses the WebView so JS timers and any playing
   * media/animation inside the MPEG-H overlay stop while the app is backgrounded, rather than only
   * stopping once the fragment is destroyed.
   */
  @Override
  public void onPause() {
    super.onPause();
    if (webView != null) {
      webView.onPause();
    }
  }

  /**
   * Called when the fragment becomes resumed again. Resumes the WebView paused in {@link
   * #onPause()}.
   */
  @Override
  public void onResume() {
    super.onResume();
    if (webView != null) {
      webView.onResume();
    }
  }

  /**
   * Called when the view hierarchy previously created by {@link #onCreateView} is being removed.
   *
   * <p>Resets the flags that describe the (now-gone) {@link WebView}'s load state, in case this
   * fragment instance's view is ever recreated without the fragment itself being destroyed (e.g. a
   * future refactor puts it in a back stack or a ViewPager): without this, a stale {@code
   * webViewInitialized = true}/{@code pageLoaded = true} from the previous WebView would make
   * {@code onPageFinished} skip initializing the new one, or make {@link #processOsdConfig} try to
   * run JS against a page that hasn't finished loading yet. {@link #osdXml} is deliberately left
   * as-is: it's the last known MPEG-H UI config, and once the new WebView's page finishes loading,
   * {@code onPageFinished} uses it to re-initialize the new instance.
   */
  @Override
  public void onDestroyView() {
    pageLoaded = false;
    webViewInitialized = false;
    super.onDestroyView();
  }

  /** Called when the fragment is no longer in use. */
  @Override
  public void onDestroy() {
    osdXml = null;
    if (webView != null) {
      webView.removeJavascriptInterface("Android");
      webView.clearHistory();
      webView.clearCache(true);
      webView.onPause();
      webView.removeAllViews();
      webView.destroyDrawingCache();
      ViewParent parent = webView.getParent();
      if (parent instanceof ViewGroup) {
        ((ViewGroup) parent).removeView(webView);
      }
      webView.destroy();
      webView = null;
    }
    mUiListener = null;
    super.onDestroy();
  }

  // Start region MPEG-H Browser UI: JavaScript interface
  /**
   * Sets the MpeghUiCommandListener.
   *
   * @param listener MpeghUiCommandListener
   */
  public void setMpeghUiCommandListener(MpeghUiCommandListener listener) {
    mUiListener = listener;
  }

  // End region MPEG-H Browser UI: JavaScript interface

  // Start region MPEG-H Browser UI: AudioSceneConfig reception
  /**
   * Initiates parsing the XML Data for MPEG-H.
   *
   * @param osd String in XML Format
   */
  public void processOsdConfig(String osd) {
    osdXml = osd;
    if (webView == null || !pageLoaded) {
      // The WebView isn't ready yet; onPageFinished() will apply the stored osdXml once the
      // page has finished loading.
      return;
    }
    if (!webViewInitialized) {
      loadWebViewElements();
    } else {
      webView.evaluateJavascript("loadAudioScene(" + JSONObject.quote(osdXml) + ");", null);
    }
  }

  // End region MPEG-H Browser UI: AudioSceneConfig reception

  // Start region MPEG-H Browser UI: key event
  /**
   * Called to process key events. The function can be overwritten to intercept all key events
   * before they are dispatched to the window.
   *
   * @param event KeyEvent
   * @return Boolean value stating if the event could be handled
   */
  public boolean dispatchKeyEvent(KeyEvent event) {
    boolean handled = false;
    if (isVisible() && event.getAction() == KeyEvent.ACTION_DOWN) {
      handled = handleKeyDownEvent(event);
    }
    return handled;
  }

  /**
   * Handles the navigation with the remote control.
   *
   * @param event KeyEvent
   * @return Boolean value stating if the event could be handled
   */
  private boolean handleKeyDownEvent(KeyEvent event) {
    int keyCode = event.getKeyCode();

    boolean handled = false;
    switch (keyCode) {
      case KeyEvent.KEYCODE_BUTTON_B:
      case KeyEvent.KEYCODE_BACK:
        if (webView.getVisibility() == View.VISIBLE) {
          webView.evaluateJavascript(
              "(performKeyAction(\"back\")).toString()",
              value -> {
                // Matches the defensive style in sendCommand(): this callback runs asynchronously
                // and can arrive after the fragment has detached, so requireActivity() could throw.
                FragmentActivity activity = getActivity();
                if (value.equals("\"false\"") && activity != null) {
                  activity.getOnBackPressedDispatcher().onBackPressed();
                }
              });
        } else {
          requireActivity().getOnBackPressedDispatcher().onBackPressed();
        }
        handled = true;
        break;
      case KeyEvent.KEYCODE_DPAD_CENTER:
      case KeyEvent.KEYCODE_ENTER:
      case KeyEvent.KEYCODE_BUTTON_A:
        webView.evaluateJavascript("performKeyAction(\"select\");", null);
        handled = true;
        break;
      case KeyEvent.KEYCODE_DPAD_DOWN:
        webView.evaluateJavascript("performKeyAction(\"down\");", null);
        handled = true;
        break;
      case KeyEvent.KEYCODE_DPAD_UP:
        webView.evaluateJavascript("performKeyAction(\"up\");", null);
        handled = true;
        break;
      case KeyEvent.KEYCODE_DPAD_LEFT:
        webView.evaluateJavascript("performKeyAction(\"left\");", null);
        handled = true;
        break;
      case KeyEvent.KEYCODE_DPAD_RIGHT:
        webView.evaluateJavascript("performKeyAction(\"right\");", null);
        handled = true;
        break;
      default:
        break;
    }
    return handled;
  }

  // End region MPEG-H Browser UI: key event

  // Start region MPEG-H Browser UI: AudioSceneConfig reception
  /** Loads the WebView elements. */
  private void loadWebViewElements() {
    webView.evaluateJavascript(
        "setPreferredLabelLanguages(["
            + JSONObject.quote(MpeghPlaybackSettings.getLabelLanguage().getShortString())
            + "]);",
        null);
    webView.loadUrl("javascript:toggleAnimations(true);");
    webView.evaluateJavascript(
        "document.getElementById('mpegh-ui').style.zoom = "
            + MpeghPlaybackSettings.getWebViewScalingFactor()
            + ";loadAudioScene("
            + JSONObject.quote(osdXml)
            + ");",
        null);
    webViewInitialized = true;
  }

  // End region MPEG-H Browser UI: AudioSceneConfig reception

  /**
   * Displays a WebResource loading error to the user.
   *
   * @param request WebResourceRequest (originating request)
   * @param errorMsg String value containing the error message
   */
  private void showWebviewError(WebResourceRequest request, String errorMsg) {
    if (request != null
        && request.getUrl() != null
        && request.getUrl().equals(Uri.parse(getString(R.string.application_webview_url)))) {
      webView.loadUrl("about:blank");
      webView.setVisibility(View.GONE);

      textView.setText(getString(R.string.error_webview_load_error, errorMsg));
      textView.setVisibility(View.VISIBLE);
    }
  }

  // Start region MPEG-H Browser UI: JavaScript interface
  /**
   * Sends a command.
   *
   * @param command String value containing the command
   */
  @JavascriptInterface
  public void sendCommand(String command) {
    // sendCommand() is invoked by the WebView on its own thread, asynchronously with respect to
    // the fragment lifecycle: a call can arrive after this fragment has been detached (e.g. the
    // user navigated away right as the page posted a command). requireContext()/requireActivity()
    // would throw IllegalStateException in that case; use the non-throwing getters and bail out
    // instead, matching the defensive style already used elsewhere in this class.
    Context context = getContext();
    if (context == null) {
      return;
    }

    try {
      MpeghXmlConverter.ActionEvent actionEvent = MpeghXmlConverter.parseActionEvent(command);
      if (actionEvent != null
          && MpeghXmlConverter.UI_EVENT_TYPE.AUDIO_LANGUAGE_SELECTED.getValue()
              == actionEvent.actionType) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = prefs.edit();

        for (MpeghAudioLanguage audioLanguage : MpeghAudioLanguage.values()) {
          if (audioLanguage.getShortString().equals(actionEvent.paramText)) {
            MpeghPlaybackSettings.setAudioLanguage(audioLanguage);
            editor.putInt(
                MpeghPlaybackSettings.PREF_AUDIO_LANGUAGE,
                MpeghPlaybackSettings.getAudioLanguage().getID());
            editor.commit();
            break;
          }
        }
      }
    } catch (XmlPullParserException | IOException | NumberFormatException e) {
      Log.e(TAG, "Failed to parse MPEG-H UI command: " + command, e);
    }

    FragmentActivity activity = getActivity();
    if (activity != null) {
      activity.runOnUiThread(
          () -> {
            if (mUiListener != null) {
              mUiListener.onMpeghCommand(command);
            }
          });
    }
  }
  // End region MPEG-H Browser UI: JavaScript interface
}
