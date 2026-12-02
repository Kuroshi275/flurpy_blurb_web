using UnityEngine;
using static UnityEngine.Audio.ProcessorInstance;

public class RocketSpawnScript : MonoBehaviour
{
    LogicScript logic;
    BirdScript bird;

    public GameObject rocketObject;

    public float cooldown;

    void Start()
    {
        logic = GameObject.FindGameObjectWithTag("Game Logic").GetComponent<LogicScript>();
        bird = GetComponent<BirdScript>();
    }

    void Update()
    {
        
    }

    public void RocketLaunch()
    {
        if (Time.time - lastShot < cooldown && logic.cheatsEnabled == false ) { return; }

        Instantiate(rocketObject, 
            new Vector3(transform.position.x + 1, 
            transform.position.y, 0), 
            transform.rotation); 

        Debug.Log("Rocket is launch");

        lastShot = Time.time;
    }

    private float lastShot;
}
