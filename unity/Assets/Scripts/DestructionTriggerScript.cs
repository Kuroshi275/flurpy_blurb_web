using UnityEngine;

public class DestructionTriggerScript : MonoBehaviour
{
    void Start()
    {
        
    }

    void Update()
    {
        
    }

    void OnTriggerEnter2D(Collider2D other)
    {
        if (other.CompareTag("Cloud") || 
            other.CompareTag("Pipe") || 
            other.CompareTag("Trigger"))
        {
            Destroy(other.gameObject);
            Debug.Log(other.name + " destroy");
        }
    }
}
