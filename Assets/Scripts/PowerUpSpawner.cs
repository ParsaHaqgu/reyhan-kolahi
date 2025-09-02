using UnityEngine;

public class PowerUpSpawner : MonoBehaviour
{
    public GameObject[] powerUps;
    public float spawnInterval = 5f;

    private void Start()
    {
        if(powerUps.Length > 0)
            InvokeRepeating("SpawnPowerUp", 2f, spawnInterval);
    }

    void SpawnPowerUp()
    {
        if(powerUps.Length == 0) return;

        int index = Random.Range(0, powerUps.Length);

        float x = Random.Range(0.1f, 0.9f);
        float y = Random.Range(0.3f, 0.8f);
        Vector3 spawnPos = Camera.main.ViewportToWorldPoint(new Vector3(x, y, 10f));
        spawnPos.z = 0f;

        Instantiate(powerUps[index], spawnPos, Quaternion.identity);
    }
}
