using UnityEngine;

public class CloudMoveScript : MonoBehaviour
{
    public float moveSpeed;

    // Start is called once before the first execution of Update after the MonoBehaviour is created
    void Start()
    {
        
    }

    // Update is called once per frame
    void Update()
    {
        transform.localPosition += Vector3.left * moveSpeed * Time.deltaTime;
    }
}
