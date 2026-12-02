using UnityEngine;

public class PipesSpawnScript : MonoBehaviour
{
    public GameObject pipe;
    public GameObject pipeWithButton;    

    void Start()
    {
        pipeSpawnCooldown = 4f;
        pipeWithButtonSpawnCooldown = 3 * pipeSpawnCooldown;
    }

    void Update()
    {
        if (PipeWithButtonReady() == true) 
        { SpawnPipeWithButton(); lastPipeSpawn = Time.time; }
        else 
        { SpawnPipe(); }
    }

    public void IncreaseSpawnRate()
    {
        if (pipeSpawnCooldown == 1) { return; }

        pipeSpawnCooldown -= 0.02f;
        pipeWithButtonSpawnCooldown = 3 * pipeSpawnCooldown;

        Debug.Log("Current spawn Cooldown: " + pipeSpawnCooldown + " " + pipeWithButtonSpawnCooldown);
    }

    private bool PipeReady()
    {
        if (Time.time - lastPipeSpawn < pipeSpawnCooldown) { return false; }

        return true;
    }

    private bool PipeWithButtonReady()
    {
        if (Time.time - lastPipeWithButtonSpawn < pipeWithButtonSpawnCooldown) { return false; }

        return true;
    }

    void SpawnPipe()
    {
        if (PipeReady() == false) { return; }

        InstaPipeSpawn();       
    }

    void SpawnPipeWithButton()
    {
        if (PipeWithButtonReady() == false) { return; }

        InstaPipeWithButtonSpawn();
    }

    void InstaPipeSpawn()
    {
        Instantiate(pipe, new Vector3(transform.position.x, Random.Range(-heightOffset, heightOffset), 0), transform.rotation);

        lastPipeSpawn = Time.time;
    }

    void InstaPipeWithButtonSpawn()
    {
        Instantiate(pipeWithButton, new Vector3(transform.position.x, transform.position.y, 0), transform.rotation);

        lastPipeWithButtonSpawn = Time.time;
    }

    private float heightOffset = 3;

    private float pipeSpawnCooldown = 0;
    private float pipeWithButtonSpawnCooldown = 0;

    private float lastPipeSpawn = 0f;
    private float lastPipeWithButtonSpawn = 0f;
}
