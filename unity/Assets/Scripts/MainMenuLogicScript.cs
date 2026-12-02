using UnityEngine;
using UnityEngine.UI;
using UnityEngine.SceneManagement;

public class MainMenuLogicScript : MonoBehaviour
{
    public Button startButton;
    public Button exitButton;

    void Start()
    {
        startButton.onClick.AddListener(StartGame);
        exitButton.onClick.AddListener(ExitGame);

#if UNITY_WEBGL && !UNITY_EDITOR
        // У браузері вийти з гри неможливо (Application.Quit не працює), тому ховаємо кнопку
        exitButton.gameObject.SetActive(false);
#endif
    }

    void Update()
    {
        
    }

    void StartGame()
    {
        SceneManager.LoadScene("GameScene");
        Time.timeScale = 0f;
    }

    void ExitGame()
    {
        Application.Quit();
        Debug.Log("Exit");
    }
}
