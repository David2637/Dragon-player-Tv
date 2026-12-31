package com.dragon.tv;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private WebView webView;

    private final String remoteNavigationScript =
        "(function() {" +
        "if (window.__dragonRemoteReady) return; window.__dragonRemoteReady = true;" +
        "var style=document.createElement('style');" +
        "style.textContent=':focus{outline:3px solid #ffe04b!important;outline-offset:3px!important;box-shadow:0 0 0 2px #07111f,0 0 14px #ffe04b!important}';" +
        "document.head.appendChild(style);" +
        "function items(){return Array.from(document.querySelectorAll('button,a[href],input,select,textarea,video,[tabindex],[role=button]')).filter(function(e){var r=e.getBoundingClientRect(),s=getComputedStyle(e);return !e.disabled&&e.tabIndex!==-1&&s.display!=='none'&&s.visibility!=='hidden'&&r.width>0&&r.height>0;});}" +
        "function focusFirst(){var a=items();if(a.length){a[0].focus();a[0].scrollIntoView({block:'nearest',inline:'nearest'});}}" +
        "window.__dragonRemoteMove=function(dir){var active=document.activeElement;" +
        "if(active&&(active.tagName==='INPUT'||active.tagName==='TEXTAREA'||active.tagName==='SELECT')&&(dir==='left'||dir==='right'))return;" +
        "var a=items();if(!a.length)return;var current=a.indexOf(active);if(current<0){focusFirst();return;}" +
        "var c=a[current].getBoundingClientRect(),cx=c.left+c.width/2,cy=c.top+c.height/2,best=null,bestScore=Infinity;" +
        "a.forEach(function(e,i){if(i===current)return;var r=e.getBoundingClientRect(),x=r.left+r.width/2,y=r.top+r.height/2,dx=x-cx,dy=y-cy,primary,secondary;" +
        "if(dir==='left'){if(dx>=-2)return;primary=-dx;secondary=Math.abs(dy);}else if(dir==='right'){if(dx<=2)return;primary=dx;secondary=Math.abs(dy);}else if(dir==='up'){if(dy>=-2)return;primary=-dy;secondary=Math.abs(dx);}else{if(dy<=2)return;primary=dy;secondary=Math.abs(dx);}" +
        "var score=primary+secondary*2.2;if(score<bestScore){bestScore=score;best=e;}});" +
        "if(best){best.focus();best.scrollIntoView({block:'nearest',inline:'nearest',behavior:'smooth'});}};" +
        "window.__dragonRemoteSelect=function(){var e=document.activeElement;if(!e||e===document.body){focusFirst();return;}if(e.tagName==='VIDEO'){if(e.paused)e.play();else e.pause();return;}e.click();};" +
        "document.addEventListener('focusin',function(e){if(e.target&&e.target.scrollIntoView)e.target.scrollIntoView({block:'nearest',inline:'nearest'});});" +
        "setTimeout(focusFirst,700);" +
        "})();";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );

        webView = new WebView(this);
        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript(remoteNavigationScript, null);
                view.requestFocus();
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.setBackgroundColor(0xFF07111F);

        setContentView(webView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));
        webView.loadUrl("https://david2637.github.io/Dragon-player-Tv/");
        webView.requestFocus();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (webView != null) {
            switch (keyCode) {
                case KeyEvent.KEYCODE_DPAD_UP:
                    webView.evaluateJavascript("window.__dragonRemoteMove&&window.__dragonRemoteMove('up')", null);
                    return true;
                case KeyEvent.KEYCODE_DPAD_DOWN:
                    webView.evaluateJavascript("window.__dragonRemoteMove&&window.__dragonRemoteMove('down')", null);
                    return true;
                case KeyEvent.KEYCODE_DPAD_LEFT:
                    webView.evaluateJavascript("window.__dragonRemoteMove&&window.__dragonRemoteMove('left')", null);
                    return true;
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    webView.evaluateJavascript("window.__dragonRemoteMove&&window.__dragonRemoteMove('right')", null);
                    return true;
                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                    webView.evaluateJavascript("window.__dragonRemoteSelect&&window.__dragonRemoteSelect()", null);
                    return true;
                case KeyEvent.KEYCODE_BACK:
                    if (webView.canGoBack()) {
                        webView.goBack();
                    } else {
                        return super.onKeyDown(keyCode, event);
                    }
                    return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
