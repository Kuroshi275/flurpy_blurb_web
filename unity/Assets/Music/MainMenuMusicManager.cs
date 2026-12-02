using UnityEngine;
using UnityEngine.Audio;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

public class MainMenuMusicManager : MonoBehaviour
{
    public static MainMenuMusicManager instance;

    public AudioMixer audioMixer;

    public AudioSource musicSource;

    [System.Serializable]
    public class MusicTrack
    {
        public string trackName;   // must match Scene name
        public AudioClip music;
    }

    public MusicTrack[] tracks;

    void Awake()
    {
        if (instance != null)
        {
            Destroy(gameObject);
            return;
        }

        instance = this;
        DontDestroyOnLoad(gameObject);

        SceneManager.sceneLoaded += OnSceneLoaded;
    }

    void OnSceneLoaded(Scene scene, LoadSceneMode mode)
    {
        PlayMusicForScene(scene.name);
    }

    void PlayMusicForScene(string trackName)
    {
        foreach (var track in tracks)
        {
            if (track.trackName == trackName)
            {
                if (musicSource.clip == track.music) return;

                musicSource.clip = track.music;
                musicSource.loop = true;
                musicSource.Play();
                return;
            }
        }
    }
}
