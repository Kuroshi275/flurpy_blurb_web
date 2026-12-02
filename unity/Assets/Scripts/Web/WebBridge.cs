using System.Runtime.InteropServices;
using UnityEngine;

/// <summary>
/// Зв'язок гри зі сторінкою браузера (React) у WebGL-збірці.
///
/// NotifyRunStarted() / NotifyGameOver(score) викликають функції
/// з Assets/Plugins/WebGL/WebBridge.jslib, а ті - window.onUnity* у сторінці.
///
/// Об'єкт "WebBridge" створюється автоматично при старті гри,
/// тому в сцени нічого додавати не треба.
/// У редакторі Unity та в desktop-збірці виклики JS просто пропускаються.
/// </summary>
public class WebBridge : MonoBehaviour
{
    private static float runStartTime = -1f;

#if UNITY_WEBGL && !UNITY_EDITOR
    [DllImport("__Internal")] private static extern void WebBridge_Ready();
    [DllImport("__Internal")] private static extern void WebBridge_RunStarted();
    [DllImport("__Internal")] private static extern void WebBridge_GameOver(int score, int durationMs);
#endif

    [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.AfterSceneLoad)]
    private static void CreateReceiver()
    {
        if (FindFirstObjectByType<WebBridge>() != null) return;

        var bridgeObject = new GameObject("WebBridge");
        bridgeObject.AddComponent<WebBridge>();
        DontDestroyOnLoad(bridgeObject);

#if UNITY_WEBGL && !UNITY_EDITOR
        WebBridge_Ready();
#endif
    }

    /// <summary>Викликається при першому помаху крил (гра реально почалась).</summary>
    public static void NotifyRunStarted()
    {
        runStartTime = Time.time;
        Debug.Log("[WebBridge] Run started");

#if UNITY_WEBGL && !UNITY_EDITOR
        WebBridge_RunStarted();
#endif
    }

    /// <summary>Викликається один раз при програші. Тривалість рахується в ігровому часі (без пауз).</summary>
    public static void NotifyGameOver(int score)
    {
        int durationMs = runStartTime < 0f ? 0 : Mathf.RoundToInt((Time.time - runStartTime) * 1000f);
        runStartTime = -1f;
        Debug.Log("[WebBridge] Game over: score=" + score + ", durationMs=" + durationMs);

#if UNITY_WEBGL && !UNITY_EDITOR
        WebBridge_GameOver(score, durationMs);
#endif
    }
}
