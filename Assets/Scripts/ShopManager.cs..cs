using UnityEngine;
using UnityEngine.UI;

public class ShopManager : MonoBehaviour
{
    [Header("Scroll Settings")]
    public ScrollRect scrollRect;
    public float scrollStep = 0.25f;

    [Header("Navigation Buttons")]
    public Button btnLeft;
    public Button btnRight;

    [Header("Shop Items")]
    public Transform contentParent;     // Content داخل ScrollView
    public GameObject[] ballPrefabs;    // Prefabهای توپ

    [Header("Shop Panel")]
    public GameObject shopPanel;        // پنل فروشگاه که باید باز/بسته شود
    public GameObject darkOverlay;      // اورلی تیره زیر پنل

    void Start()
    {
        // اضافه کردن Prefabها
        PopulateShop();

        // دکمه‌ها را وصل کن
        if (btnLeft != null)
            btnLeft.onClick.AddListener(ScrollLeft);

        if (btnRight != null)
            btnRight.onClick.AddListener(ScrollRight);
    }

    void PopulateShop()
    {
        if (contentParent == null || ballPrefabs == null) return;

        foreach (GameObject prefab in ballPrefabs)
        {
            if (prefab != null)
            {
                GameObject item = Instantiate(prefab);
                item.transform.SetParent(contentParent, false);
            }
        }
    }

    public void ScrollLeft()
    {
        if (scrollRect == null) return;
        float newPos = Mathf.Clamp01(scrollRect.horizontalNormalizedPosition - scrollStep);
        scrollRect.horizontalNormalizedPosition = newPos;
    }

    public void ScrollRight()
    {
        if (scrollRect == null) return;
        float newPos = Mathf.Clamp01(scrollRect.horizontalNormalizedPosition + scrollStep);
        scrollRect.horizontalNormalizedPosition = newPos;
    }

    // --------------------------
    // توابع باز و بسته کردن پنل
    // --------------------------
    public void OpenShop()
    {
        if (shopPanel != null)
            shopPanel.SetActive(true);

        if (darkOverlay != null)
            darkOverlay.SetActive(true);
    }

    public void CloseShop()
    {
        if (shopPanel != null)
            shopPanel.SetActive(false);

        if (darkOverlay != null)
            darkOverlay.SetActive(false);
    }
}
