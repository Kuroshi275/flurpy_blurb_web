// Міст Unity -> JavaScript для WebGL-збірки.
// Unity автоматично підключає .jslib-файли з папки Assets/Plugins/WebGL.
// Функції нижче викликаються з C# (див. Assets/Scripts/Web/WebBridge.cs)
// і передають події у сторінку React через глобальні функції window.onUnity*.

mergeInto(LibraryManager.library, {

  WebBridge_Ready: function () {
    if (typeof window.onUnityReady === 'function') {
      window.onUnityReady();
    }
  },

  WebBridge_RunStarted: function () {
    if (typeof window.onUnityRunStarted === 'function') {
      window.onUnityRunStarted();
    }
  },

  WebBridge_GameOver: function (score, durationMs) {
    if (typeof window.onUnityGameOver === 'function') {
      window.onUnityGameOver(score, durationMs);
    }
  }

});
