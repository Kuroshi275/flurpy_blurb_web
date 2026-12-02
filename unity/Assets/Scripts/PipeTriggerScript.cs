using UnityEngine;

public class PipeTriggerScript : MonoBehaviour
{
    void Start()
    {
        logic = GameObject.FindGameObjectWithTag("Game Logic").GetComponent<LogicScript>();
    }

    void Update()
    {
        
    }

    void OnTriggerEnter2D(Collider2D collision)
    {
        if (collision.CompareTag("Bird"))
        {
            logic.AddScore();
        }
    }

    private LogicScript logic;

}
