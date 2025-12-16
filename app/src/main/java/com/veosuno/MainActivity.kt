package com.veosuno

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.media.session.PlaybackState
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.M
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.CookieSyncManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.common.util.concurrent.ListenableFuture
import androidx.core.net.toUri

class MainActivity : AppCompatActivity() {
    private var isAppCanRotate = false
    private var checkURL = "https://veosuno.ru"
    private var loadedWeBPage  : Boolean = false
    private val networkMonitor = NetworkMonitorUtil(this)

    private var loadFinish : Boolean = false
    private var webView: WebView? = null
    var jdhebKkdme: ValueCallback<Uri>? = null
    var mLoArray: ValueCallback<Array<Uri>>? = null
    lateinit var refSwipeLayout : SwipeRefreshLayout

    val noSignalData = "<!DOCTYPE html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover' /><link rel='stylesheet' href='style.css'></head><body><img src='no-signal.svg' /></body></html>";

    private val mMessageReceiver = object : BroadcastReceiver() {
        override fun onReceive (context : Context?, intentM : Intent?) {
        val receivedData = intentM!!.getStringExtra("key_name");
            if (loadFinish) {
                val script = "javascript:receiveDataFromAndroid('$receivedData');"
                webView!!.evaluateJavascript(script, null)
            }
      }
  }



    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)





          enableEdgeToEdge()

            setContentView(R.layout.activity_main)
         refSwipeLayout = findViewById<SwipeRefreshLayout>(R.id.swipe_refresh_layout)

        WindowCompat.enableEdgeToEdge(window)
            webView = findViewById<WebView>(R.id.webView)


        requestAllPermissions(this)

            CookieManager.getInstance().setAcceptCookie(true)
            if (isAppCanRotate) {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            } else {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }

        //initWebView(url = checkURL)

        val serviceIntent: Intent = Intent(this, PlaybackState::class.java)
        startService(serviceIntent)

        LocalBroadcastManager.getInstance(this).registerReceiver(
            mMessageReceiver, IntentFilter("Playback"))


        ViewCompat.setOnApplyWindowInsetsListener(refSwipeLayout) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                leftMargin = insets.left
                bottomMargin = insets.bottom
                rightMargin = insets.right
            }

            WindowInsetsCompat.CONSUMED
          }

        controllerFuture = MediaController.Builder(this, sessionToken).buildAsync()
        controllerFuture.addListener({
            val nameMP3 = "AVCartRollShortеtwo.mp3"
            val mediaController = controllerFuture.get()
            mediaController.setMediaItem(MediaItem.fromUri("asset:///$nameMP3"))
            mediaController.prepare()
            mediaController.play() // This command starts the service as a foreground service
        }, ContextCompat.getMainExecutor(this))


        if (isNetworkAvailable(applicationContext)) {

            initWebView(checkURL)
           // startWebApp()
            loadedWeBPage = true;
        } else {
            webView!!.loadDataWithBaseURL("file:///android_asset/", noSignalData, "text/html", "utf-8", null);
            loadedWeBPage = false;
        }


        networkMonitor.result = { isAvailable, type ->
            runOnUiThread {
                when (isAvailable) {
                    true -> {
                        if (!loadedWeBPage) {
                            initWebView(checkURL)
                            loadedWeBPage = true;
                        }
                    }

                    false -> {
                        webView!!.loadDataWithBaseURL(
                            "file:///android_asset/",
                            noSignalData,
                            "text/html",
                            "utf-8",
                            null
                        );
                        loadedWeBPage = false;
                    }
                }
            }
        }
    }




    override fun onBackPressed() {
          //  super.onBackPressed()
            if (webView != null && webView!!.canGoBack()) {
                webView!!.goBack()
            }
        }


    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mMessageReceiver)
    }

    private lateinit var controllerFuture: ListenableFuture<MediaController>
    private val sessionToken by lazy {
        SessionToken(this, ComponentName(this, PlaybackService::class.java))
    }

    override fun onStart() {
        super.onStart()

//        controllerFuture = MediaController.Builder(this, sessionToken).buildAsync()
//        controllerFuture.addListener({
//            val nameMP3 = "AVCartRollShortеtwo.mp3"
//            val mediaController = controllerFuture.get()
//            mediaController.setMediaItem(MediaItem.fromUri("asset:///$nameMP3"))
//            mediaController.prepare()
//            mediaController.play() // This command starts the service as a foreground service
//        }, ContextCompat.getMainExecutor(this))

    }

//    override fun onStop() {
//        super.onStop()
//        MediaController.releaseFuture(controllerFuture)
//    }
        private fun initWebView(url: String) {

            webView!!.webViewClient = object : WebViewClient() {

                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {

                     Log.d(" s", " what loading $url")
                    val intent = Intent(Intent.ACTION_VIEW, url!!.toUri())
                    //startActivity(intent)
                    view?.context?.startActivity(intent)

                    return super.shouldOverrideUrlLoading(view, url)
                }

//                override fun shouldOverrideUrlLoading(
//                    view: WebView?,
//                    request: WebResourceRequest?
//                ): Boolean {
//                   // CookieSyncManager.getInstance().sync()
//                   // CookieManager.getInstance().setAcceptThirdPartyCookies(view, true)
//                    //view!!.loadUrl(request!!.url.toString())
//
//                    Log.d("df", " my url = ${url}")
//                    if(url.equals("https://veosuno.ru")){
//                        Log.d("df", " my URL to GO = ${url.toUri()}")
//                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Veo_suno"))
//                        //startActivity(intent)
//                        view?.context?.startActivity(intent)
//                    }
//                    // https://veosuno.ru
//                    //Log.d("df", " my URL to GO = ${url.toUri()}")
//                    //val intent = Intent(Intent.ACTION_VIEW, url.toUri())
//                    //startActivity(intent)
//                    //view?.context?.startActivity(intent)
//                    return super.shouldOverrideUrlLoading(view, request)
//                }


                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        CookieManager.getInstance().flush()
                    } else {
                        CookieSyncManager.getInstance().sync()
                    }
                    CookieSyncManager.getInstance().sync()

                    val cookies = CookieManager.getInstance().getCookie(url)
                    Log.d("===COOKIES AFTER FINISH", "All the cookies in a string:$cookies")
                    loadFinish = true

                }
            }

            webView!!.scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
            webView!!.isVerticalScrollBarEnabled = true
            CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
            webView!!.settings.javaScriptEnabled = true
            webView!!.settings.javaScriptCanOpenWindowsAutomatically = true
            webView!!.settings.domStorageEnabled = true
            webView!!.settings.loadWithOverviewMode = true
            webView!!.settings.useWideViewPort = true
            webView!!.settings.saveFormData = true
            webView!!.settings.cacheMode = WebSettings.LOAD_NO_CACHE
            webView!!.settings.setRenderPriority(WebSettings.RenderPriority.HIGH)
            webView!!.setLayerType(View.LAYER_TYPE_HARDWARE, null)
            webView!!.settings.mediaPlaybackRequiresUserGesture = false;


            webView!!.webChromeClient = object : WebChromeClient() {


                override fun onPermissionRequest(request: PermissionRequest?) {
                    //super.onPermissionRequest(request)

                        for (resource in request!!.resources) {
                            if (resource == PermissionRequest.RESOURCE_AUDIO_CAPTURE) {
                               Log.d("d", " OnPermission Requrst ! ")
                                try {
                                    request.grant(arrayOf<String>(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
                                } catch (e : Exception){
                                    Log.d("f", " myException = ${e.localizedMessage}")
                                }
                                    return
                            }
                        }
                        super.onPermissionRequest(request)
                }


                fun openFileChooser(uploadMes: ValueCallback<Uri>, acceptType: String, cap: String) {
                    jdhebKkdme = uploadMes
                    val iIh = Intent(Intent.ACTION_GET_CONTENT)
                    iIh.addCategory(Intent.CATEGORY_OPENABLE)
                    iIh.type = "*/*"
                    this@MainActivity.startActivityForResult(Intent.createChooser(iIh, "File choose "), FILECHOOSER_RESULT_CODE)
                }


                override fun onShowFileChooser(webView: WebView?, filePathCallback: ValueCallback<Array<Uri>>?, fileChooserParams: WebChromeClient.FileChooserParams?): Boolean {
                    if (mLoArray != null) {
                        mLoArray?.onReceiveValue(null)
                        mLoArray = null }

                    mLoArray = filePathCallback

                    val conSeledka = Intent(Intent.ACTION_GET_CONTENT)
                    conSeledka.addCategory(Intent.CATEGORY_OPENABLE)
                    conSeledka.type = "*/*"

                    val chIKOOo = Intent(Intent.ACTION_CHOOSER)
                    chIKOOo.putExtra(Intent.EXTRA_INTENT, conSeledka)
                    chIKOOo.putExtra(Intent.EXTRA_TITLE, "Choose your file")
                    chIKOOo.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(conSeledka))

                   // println(" Try to load image ! \n")
                    try {
                        println(" Try to load image 222  ! \n")
                        startActivityForResult(chIKOOo, REQUEST_SELECT_FILE)
                    } catch (e: Exception) {
                        println(" Try to load image 222 Exception exists  ! \n")
                        mLoArray = null
                        return false }
                    return true } }

            //}
                // refSwipeLayout = findViewById<SwipeRefreshLayout>(R.id.swipe_refresh_layout)


            refSwipeLayout.setOnRefreshListener {
                // Start your data update process
                webView!!.reload()
                fetchData()
            }

            webView!!.loadUrl(url)
         }


    private fun fetchData() {
        refSwipeLayout.isRefreshing = false

    }


override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    println(" Activity Result 01  ! \n")
    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP) {
        if (requestCode == REQUEST_SELECT_FILE) {
            println(" Activity Result 01  4455 ! \n")
            if (mLoArray == null) {
                println(" Activity Re uuII***! \n")
                return }
            println(" Activity Result 01  ok REceive !!!  \n") //      was intent
            mLoArray?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data))
            mLoArray = null }
    } else if (requestCode == FILECHOOSER_RESULT_CODE) {
        println(" Activity Result 01 88 ! \n")
        if (jdhebKkdme == null) {
            println(" Activity Res NULL  ! \n")
            return }
        var rt: Uri? = null
        if (intent != null || requestCode == RESULT_OK) {
            rt = intent.data
        }
        jdhebKkdme?.onReceiveValue(rt)
        println(" Activity Result 03  ! \n")
        jdhebKkdme = null }
}






    private fun requestAllPermissions(context: Context) {
        val permissionsToRequest = mutableListOf<String>()
        if (checkSelfPermission(android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(android.Manifest.permission.CAMERA)
        }

        if (checkSelfPermission(android.Manifest.permission.MODIFY_AUDIO_SETTINGS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(android.Manifest.permission.MODIFY_AUDIO_SETTINGS)
        }

        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(android.Manifest.permission.RECORD_AUDIO)
        }

        if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(android.Manifest.permission.ACCESS_FINE_LOCATION);
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissions(permissionsToRequest.toTypedArray(), 123)
        }

    }

    private fun wantsMedia(acceptTypes: Array<String>): Boolean {
        val types = acceptTypes.filter { it.isNotBlank() }.map { it.lowercase() }
        if (types.isEmpty()) return false
        return types.any { it.startsWith("image/") || it.startsWith("video/") }
    }

    private fun buildPickRequest(acceptTypes: Array<String>): PickVisualMediaRequest {
        val types = acceptTypes.filter { it.isNotBlank() }.map { it.lowercase() }
        val wantsImage = types.any { it.startsWith("image/") || it == "image/*" }
        val wantsVideo = types.any { it.startsWith("video/") || it == "video/*" }
        val media = when {
            wantsImage && wantsVideo -> ActivityResultContracts.PickVisualMedia.ImageAndVideo
            wantsVideo -> ActivityResultContracts.PickVisualMedia.VideoOnly
            else -> ActivityResultContracts.PickVisualMedia.ImageOnly
        }
        return PickVisualMediaRequest(media)
    }

        private fun isNetworkAvailable(context: Context): Boolean {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            if (SDK_INT >= M) {
                val nw      = connectivityManager.activeNetwork ?: return false
                val actNw = connectivityManager.getNetworkCapabilities(nw) ?: return false
                return when {
                    actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
                    actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
                    //for other device how are able to connect with Ethernet
                    actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
                    //for check internet over Bluetooth
                    actNw.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> true
                    else -> false
                }
            } else {
                val nwInfo = connectivityManager.activeNetworkInfo ?: return false
                return nwInfo.isConnected
            }
        }


    override fun onResume() {
        super.onResume()
        networkMonitor.register()
    }

    override fun onStop() {
        super.onStop()
        networkMonitor.unregister()
        MediaController.releaseFuture(controllerFuture)
    }

        companion object {
        @JvmField
        val REQUEST_SELECT_FILE: Int = 100
        @JvmField
        val FILECHOOSER_RESULT_CODE: Int = 1
    }

       }
