using UnityEngine;

public class PowerUp : MonoBehaviour
{
    public enum PowerUpType { ExtraScore, ExtraLife, LoseLife }
    public PowerUpType type;
    public int value = 1;
    public float lifeTime = 3f;

    private void Start()
    {
        Destroy(gameObject, lifeTime); // حذف خودکار
    }

    private void OnTriggerEnter2D(Collider2D collision)
    {
        if(collision.CompareTag("Player"))
        {
            if(GameManager.Instance != null)
            {
                switch(type)
                {
                    case PowerUpType.ExtraScore:
                        GameManager.Instance.AddScore(value);
                        break;
                    case PowerUpType.ExtraLife:
                        GameManager.Instance.GainLife(value);
                        break;
                    case PowerUpType.LoseLife:
                        GameManager.Instance.LoseLife(value);
                        break;
                }
            }
            Destroy(gameObject); // حذف پس از برخورد
        }
    }
}
