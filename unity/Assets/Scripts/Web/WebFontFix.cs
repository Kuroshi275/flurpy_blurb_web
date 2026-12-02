using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

/// <summary>
/// У браузері (WebGL) Unity не має доступу до шрифтів Windows, а вбудований шрифт
/// Legacy Text не містить кирилиці - українські написи виходять порожніми.
/// Цей скрипт після завантаження кожної сцени підміняє шрифт усіх UI Text
/// на LiberationSans (з кирилицею) з Assets/Resources/WebFonts.
/// У desktop-версії нічого не змінюється.
/// </summary>
public static class WebFontFix
{
#if UNITY_WEBGL && !UNITY_EDITOR
    private static Font cyrillicFont;

    [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.BeforeSceneLoad)]
    private static void Init()
    {
        cyrillicFont = Resources.Load<Font>("WebFonts/LiberationSans");
        if (cyrillicFont == null)
        {
            Debug.LogWarning("[WebFontFix] Font Resources/WebFonts/LiberationSans not found");
            return;
        }
        SceneManager.sceneLoaded += (scene, mode) => ApplyFont();
    }

    private static void ApplyFont()
    {
        Text[] texts = Object.FindObjectsByType<Text>(FindObjectsInactive.Include, FindObjectsSortMode.None);
        foreach (Text text in texts)
        {
            text.font = cyrillicFont;
        }
    }
#endif
}
