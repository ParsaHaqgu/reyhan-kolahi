using UnityEngine;
using UnityEngine.UI;

public class ShopItem : MonoBehaviour
{
    [Header("UI References")]
    public Image ballImage;       // تصویر توپ
    public Button btnAction;      // دکمه خرید یا رایگان

    [Header("Ball Info")]
    public bool isFree = true;    // رایگان یا خریدنی
    public string ballName;       // اسم توپ برای اعمال در بازی
    public GameObject ballPrefab; // توپ واقعی بازی که جایگزین می‌شود
    public string productID;      // برای خرید در کافه بازار

    private ShopManager shopManager;

    void Start()
    {
        shopManager = FindObjectOfType<ShopManager>();

        if (btnAction != null)
        {
            btnAction.onClick.AddListener(OnButtonClicked);
        }

        // تنظیم متن یا تصویر دکمه
        if (isFree)
            btnAction.GetComponentInChildren<Text>().text = "رایگان";
        else
            btnAction.GetComponentInChildren<Text>().text = "خرید";
    }

    void OnButtonClicked()
    {
        if (isFree)
        {
            ApplyBall();
        }
        else
        {
            BuyBall();
        }
    }

    void ApplyBall()
    {
        if (ballPrefab != null && GameManager.Instance != null)
        {
            // حذف توپ قبلی در صحنه بازی
            if (GameManager.Instance.ball != null)
            {
                Destroy(GameManager.Instance.ball.gameObject);
            }

            // جایگزینی توپ
            GameObject newBall = Instantiate(ballPrefab);
            GameManager.Instance.ball = newBall.GetComponent<BallController>();
        }

        // بستن فروشگاه
        if (shopManager != null)
            shopManager.CloseShop();
    }

    void BuyBall()
    {
        Debug.Log("درخواست خرید محصول: " + productID);
        // اینجا API کافه بازار صدا زده می‌شود
        // بعد از موفقیت، ApplyBall()
        // مثال:
        // CafeBazaarAPI.Buy(productID, OnPurchaseSuccess);
    }

    void OnPurchaseSuccess()
    {
        ApplyBall();
    }
}
