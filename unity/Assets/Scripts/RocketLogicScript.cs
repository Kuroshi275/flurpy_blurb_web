using Unity.VisualScripting;
using UnityEngine;

public class RocketLogicScript : MonoBehaviour
{
    [SerializeField] float moveSpeed;

    void Start()
    {

    }

    void Update()
    {
        transform.localPosition += Vector3.right * moveSpeed * Time.deltaTime;
    }

    private void OnTriggerEnter2D(Collider2D collision)
    {
        Destroy(gameObject); 
        Debug.Log("Rocket boom"); 
    }
}
