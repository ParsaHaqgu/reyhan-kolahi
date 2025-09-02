using UnityEngine;
using UnityEngine.UI;

public class ShopUIManager : MonoBehaviour
{
    [Header("Panels")]
    public GameObject panelShop;       // پنل فروشگاه
    public GameObject darkOverlay;     // لایه تاریک پشت پنل

    [Header("Buttons")]
    public Button btnClose;            // دکمه کلوز

    void Start()
    {
        // ابتدا پنل و Overlay خاموش باشد
        panelShop.SetActive(false);
        darkOverlay.SetActive(false);

        // وصل کردن دکمه کلوز
        if (btnClose != null)
            btnClose.onClick.AddListener(CloseShop);
    }

    // تابع باز کردن فروشگاه
    public void OpenShop()
    {
        panelShop.SetActive(true);
        darkOverlay.SetActive(true);
    }

    // تابع بستن فروشگاه
    public void CloseShop()
    {
        panelShop.SetActive(false);
        darkOverlay.SetActive(false);
    }
}
