using UnityEngine;

public class PipesMoveScript : MonoBehaviour
{
    public static float moveSpeed = 3f;

    void Start()
    {
 
    }

    void Update()
    {
        transform.localPosition += Vector3.left * moveSpeed * Time.deltaTime;
    }

    public static void AccelerateMoveSpeed()
    {
        moveSpeed += 0.01f;

        Debug.Log("Current speed: " +  moveSpeed);
    }
}
