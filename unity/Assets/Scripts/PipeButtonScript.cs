using UnityEngine;

public class ButtonScript : MonoBehaviour
{
    public enum ButtonPosition { Top, Bottom }

    [SerializeField] private GameObject topPipe;
    [SerializeField] private GameObject bottomPipe;

    void Start()
    {
        SetRandomButtonPosition();
    }

    void Update()
    {
        if (buttonWasPressed == true)
        {
            moveTimer += Time.deltaTime;

            topPipe.transform.localPosition += Vector3.up * pipeOpenMoveSpeed * Time.deltaTime;
            bottomPipe.transform.localPosition += Vector3.down * pipeOpenMoveSpeed * Time.deltaTime;

            if (position == ButtonPosition.Top) 
            { 
                transform.localPosition += Vector3.up * pipeOpenMoveSpeed * Time.deltaTime; 
            }
            else
            { 
                transform.localPosition += Vector3.down * pipeOpenMoveSpeed * Time.deltaTime; 
            }
        }

        if (moveTimer > 1f)
        {
            buttonWasPressed = false;
            moveTimer = 0f;
        }
    }

    private void SetRandomButtonPosition()
    {
        float currentX = transform.localPosition.x;

        position = (ButtonPosition)Random.Range(0, 2);

        switch (position)
        {
            case ButtonPosition.Top:
                transform.localPosition = new Vector2(currentX, Random.Range(1, 4));

                Debug.Log("Button position: Top at " + transform.localPosition.y);
                break;

            case ButtonPosition.Bottom:
                transform.localPosition = new Vector2(currentX, -Random.Range(1, 4));

                Debug.Log("Button position: Bottom at " + transform.localPosition.y);
                break;
        }
    }

    private void OnTriggerEnter2D(Collider2D other)
    {
        if (other.CompareTag("Rocket"))
        {
            buttonWasPressed = true;
            moveTimer = 0f;
        }
    }

    private ButtonPosition position;

    private bool buttonWasPressed = false;

    private float pipeOpenMoveSpeed = 4f;
    private float moveTimer = 0f;
}
