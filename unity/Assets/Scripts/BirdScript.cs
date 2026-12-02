using Unity.VisualScripting;
using UnityEngine;
using UnityEngine.InputSystem;

public class BirdScript : MonoBehaviour
{
    RocketSpawnScript rocketSpawn;
    GameOverLogicScript gameOver;

    public Rigidbody2D myRigidbody;
    public float flapStrength;

    public bool isActive = true;

    // Чи вже був перший помах крил у цьому забігу (для WebBridge)
    private bool runStarted = false;

    void Start()
    {
        rocketSpawn = GetComponent<RocketSpawnScript>();
        gameOver = GameObject.FindGameObjectWithTag("Game Over Logic").GetComponent<GameOverLogicScript>();
    }

    void Update()
    {
        if (Keyboard.current.spaceKey.isPressed && isActive) 
        {
            myRigidbody.linearVelocityY = flapStrength;
            Time.timeScale = 1f;

            if (!runStarted)
            {
                runStarted = true;
                WebBridge.NotifyRunStarted();
            }
        }

        if (Mouse.current.leftButton.wasPressedThisFrame && isActive)
        {
            rocketSpawn.RocketLaunch();
        }
    }

    void OnTriggerEnter2D(Collider2D other)
    {
        if (other.CompareTag("Trigger")) { return; }
        gameOver.GameOver();
    }
}
