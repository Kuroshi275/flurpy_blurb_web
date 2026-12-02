using UnityEngine;
using UnityEngine.InputSystem;
using UnityEngine.SceneManagement;
using UnityEngine.SocialPlatforms.Impl;
using UnityEngine.UI;

public class LogicScript : MonoBehaviour
{
    private PipesSpawnScript pipesSpawn;

    [SerializeField] private GameObject pauseMenu;
    [SerializeField] public bool cheatsEnabled = false;

    public int currentScore;
    public Text scoreNumberInPlayingScreen;

    void Start()
    {
        pipesSpawn = GameObject.FindGameObjectWithTag("Pipes Spawner").GetComponent<PipesSpawnScript>();

        PipesMoveScript.moveSpeed = 2f;
    }

    void Update()
    {
        if (Keyboard.current.wKey.wasPressedThisFrame && cheatsEnabled == true)
        {
            currentScore += 5;
            scoreNumberInPlayingScreen.text = currentScore.ToString();

            PipesMoveScript.AccelerateMoveSpeed();
            pipesSpawn.IncreaseSpawnRate();
        }
    }

    public void AddScore()
    {
        currentScore += 1;
        scoreNumberInPlayingScreen.text = currentScore.ToString();

        if (currentScore % 5 == 0) 
        { 
            PipesMoveScript.AccelerateMoveSpeed(); 
            pipesSpawn.IncreaseSpawnRate();
        }
    }
}
