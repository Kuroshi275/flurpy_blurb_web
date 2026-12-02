using UnityEngine;

public class GameSceneBackgroundScript : MonoBehaviour
{
    [SerializeField] private Renderer[] backgroundRenderers;
    [SerializeField] private float[] layerSpeeds;

    void Start()
    {

    }

    void Update()
    {
        for (int i = 0; i < backgroundRenderers.Length; i++)
        {
            backgroundRenderers[i].material.mainTextureOffset += new Vector2(layerSpeeds[i] * Time.deltaTime, 0);
        }
    }
}