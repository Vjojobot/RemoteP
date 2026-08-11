using System;
using System.Runtime.InteropServices;

namespace RemotePC.Services
{
    public class MediaKeyService
    {
        [DllImport("user32.dll")]
        private static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);


        private const uint KEYEVENTF_KEYDOWN = 0x0000;
        private const uint KEYEVENTF_KEYUP = 0x0002;


        private const byte VK_MEDIA_NEXT_TRACK = 0xB0;
        private const byte VK_MEDIA_PREV_TRACK = 0xB1;
        private const byte VK_MEDIA_PLAY_PAUSE = 0xB3;

        public void PlayPause()
        {
            PressKey(VK_MEDIA_PLAY_PAUSE);
        }

        public void NextTrack()
        {
            PressKey(VK_MEDIA_NEXT_TRACK);
        }

        public void PreviousTrack()
        {
            PressKey(VK_MEDIA_PREV_TRACK);
        }


        private void PressKey(byte keyCode)
        {
            keybd_event(keyCode, 0, KEYEVENTF_KEYDOWN, UIntPtr.Zero);
            keybd_event(keyCode, 0, KEYEVENTF_KEYUP, UIntPtr.Zero);
        }
    }
}