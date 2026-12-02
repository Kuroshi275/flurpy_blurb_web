using UnityEngine;
using UnityEngine.InputSystem;
using UnityEngine.UI;
using UnityEngine.SceneManagement;

public class PauseMenuLogicScript : MonoBehaviour
{
    public GameObject pauseMenuWindow;

    public Button resumeButton;
    public Button homeButton;
    public Button restartButton;

    BirdScript bird;

    void Start()
    {
        bird = GameObject.FindGameObjectWithTag("Bird").GetComponent<BirdScript>();

        resumeButton.onClick.AddListener(ResumeGame);
        homeButton.onClick.AddListener(ReturnToLobby);
        restartButton.onClick.AddListener(RestartGame);
    }

    void Update()
    {
        if (Keyboard.current.escapeKey.wasPressedThisFrame && bird.isActive)
        {
            ActivatePauseMenuWindow();
        }
        else if (Keyboard.current.escapeKey.wasPressedThisFrame && pauseMenuWindow.activeSelf)
        {
            ResumeGame();
        }
    }

    public void ActivatePauseMenuWindow()
    {
        pauseMenuWindow.SetActive(true);
        bird.isActive = false;
        Time.timeScale = 0f;
        Debug.Log("Pause menu is active");
    }

    void ResumeGame()
    {
        pauseMenuWindow.SetActive(false);
        bird.isActive = true;
        Debug.Log("Resume Game" +
                  "Pause menu close");
    }

    void ReturnToLobby()
    {
        SceneManager.LoadScene("MainMenu");
    }

    void RestartGame()
    {
        SceneManager.LoadScene("GameScene");
    }
}
