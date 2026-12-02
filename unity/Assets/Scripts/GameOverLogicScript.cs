using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

public class GameOverLogicScript : MonoBehaviour
{
    public Button restartButton;
    public Button homeButton;

    public int endingBestScoreNumber;
    public Text yourScore, yourBestScore;
    public GameObject yourScoreNumber, yourBestScoreNumber;

    LogicScript logic;
    BirdScript bird;

    // Захист від повторного виклику (кілька зіткнень за один кадр)
    private bool isGameOver = false;

    [SerializeField] private GameObject gameOverMenu;

    void Start()
    {
        logic = GameObject.FindGameObjectWithTag("Game Logic").GetComponent<LogicScript>();
        bird = GameObject.FindGameObjectWithTag("Bird").GetComponent <BirdScript>();

        restartButton.onClick.AddListener(RestartGame);
        homeButton.onClick.AddListener(ReturnToLobby);
    }

    void Update()
    {

    }

    [ContextMenu("Reset Best Score")]
    void ResetBestScore()
    {
        PlayerPrefs.DeleteKey("EndingCurrentScore");
        PlayerPrefs.DeleteKey("EndingBestScoreNumber");
        PlayerPrefs.Save();
    }

    public void GameOver()
    {
        if (isGameOver) return;
        isGameOver = true;

        bird.isActive = false;

        // Передаємо результат у сторінку браузера (React -> сервер)
        WebBridge.NotifyGameOver(logic.currentScore);

        Debug.Log("Game Over");
        Time.timeScale = 0f;

        SetPersonalBestScore();

        gameOverMenu.SetActive(true);
    }

    void SetPersonalBestScore()
    {   
        endingBestScoreNumber = PlayerPrefs.GetInt("EndingBestScoreNumber", 0);

        if (logic.currentScore > endingBestScoreNumber)
        {
            endingBestScoreNumber = logic.currentScore;
            PlayerPrefs.SetInt("EndingBestScoreNumber", endingBestScoreNumber);
            PlayerPrefs.Save();
        }

        yourScore.text = logic.currentScore.ToString();
        yourScoreNumber.SetActive(true);

        yourBestScore.text = endingBestScoreNumber.ToString();
        yourBestScoreNumber.SetActive(true);
    }

    void RestartGame()
    {
        SceneManager.LoadScene("GameScene");
    }

    void ReturnToLobby()
    {
        SceneManager.LoadScene("MainMenu");
    }
}
