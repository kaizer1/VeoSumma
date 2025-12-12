package com.veosuno

import android.content.Intent
import android.content.Intent.EXTRA_KEY_EVENT
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.KeyEvent.KEYCODE_MEDIA_PAUSE
import android.view.KeyEvent.KEYCODE_MEDIA_PLAY
import android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
import android.view.KeyEvent.KEYCODE_MEDIA_STOP
import android.view.KeyEvent.KEYCODE_PLUS
import android.view.KeyEvent.KEYCODE_VOLUME_UP
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.ListenableFuture



class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private var player : ExoPlayer? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()

    val sessionBuilder = MediaSession.Builder(this, player!!)

    sessionBuilder.setCallback(object  : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
           // Log.d(" df", " Callback is ACTIVE ! :LLOLD ")
            return super.onConnect(session, controller)
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle
        ): ListenableFuture<SessionResult> {

           // Log.d(" df", " onCUSTOM LLSODSLD ")
            return super.onCustomCommand(session, controller, customCommand, args)
        }

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        override fun onMediaButtonEvent(
            session: MediaSession,
            controllerInfo: MediaSession.ControllerInfo,
            intent: Intent
        ): Boolean {
           // Log.d("df", " my button event LLOD")
             super.onMediaButtonEvent(session, controllerInfo, intent)

           val ke = intent.getParcelableExtra(EXTRA_KEY_EVENT) as KeyEvent?


            sendDataToActivity(ke!!.keyCode.toString())
            // play 126, next STOP 127 =))
          //  Log.d("df", " my Media ${ke!!.keyCode}  and ${ke!!.toString()}  num ${ke!!.number}")

//            when (ke!!.keyCode) {
//
//                KEYCODE_MEDIA_PAUSE -> {
//                    Log.d("df", " KEYCODE_MEDIA_PAUSE AAA")
//
//                    sendDataToActivity("stop")
//                    return true
//                }
//
//                KEYCODE_MEDIA_PLAY_PAUSE -> {
//                    //do whatever you want
//                    sendDataToActivity("play_pause")
//                    return true
//                }
//
//                KEYCODE_MEDIA_STOP -> {
//                    sendDataToActivity("stop")
//                    return true
//                    }
//
//                KEYCODE_PLUS -> {
//                    sendDataToActivity("plus")
//                    return true
//                }
//
//                KEYCODE_MEDIA_PLAY -> {
//                    sendDataToActivity("play_media")
//                    return true
//                }
//
//               // KEYCODE_VOLUME_
//
//                KEYCODE_VOLUME_UP -> {
//                    sendDataToActivity("volume_up")
//
//                    return true
//                }
//            }
            return true
        }
    })
    mediaSession =  sessionBuilder.build()
    }


    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession


    private fun sendDataToActivity(data: String?) {
        val intent = Intent("Playback")
        // Put the data as extras
        intent.putExtra("key_name", data)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }
}