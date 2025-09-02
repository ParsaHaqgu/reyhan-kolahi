using UnityEngine;
using TMPro;
using UnityEngine.SceneManagement;
using System.Collections;

public class CountdownManager : MonoBehaviour
{
    [Header("UI Elements")]
    public TextMeshProUGUI countdownText;   // Countdown Text مستقل
    public GameObject darkOverlay;          // Panel نیمه شفاف

    [Header("Scene Settings")]
    public string sceneToLoad = "Game";     // نام Scene بازی

    [Header("Optional Audio")]
    public AudioClip countClip;             // صدای هر عدد
    public AudioClip goClip;                // صدای GO!
    private AudioSource sfxSource;

    private void Awake()
    {
        // پیدا کردن CountdownText اگر ست نشده
        if (countdownText == null)
        {
            GameObject textObj = GameObject.Find("CountdownText");
            if (textObj != null)
                countdownText = textObj.GetComponent<TextMeshProUGUI>();
        }

        // پیدا کردن DarkOverlay اگر ست نشده
        if (darkOverlay == null)
        {
            GameObject overlayObj = GameObject.Find("DarkOverlay");
            if (overlayObj != null)
                darkOverlay = overlayObj;
        }

        // ایجاد AudioSource برای افکت‌ها
        sfxSource = gameObject.AddComponent<AudioSource>();

        // مطمئن شدن از غیرفعال بودن اولیه
        if(countdownText != null) countdownText.gameObject.SetActive(false);
        if(darkOverlay != null) darkOverlay.SetActive(false);
    }

    // تابع شروع شمارش → برای دکمه Play
    public void StartCountdown()
    {
        StartCoroutine(CountdownCoroutine());
    }

    private IEnumerator CountdownCoroutine()
    {
        if(countdownText == null)
        {
            Debug.LogError("CountdownText not found!");
            yield break;
        }

        // فعال کردن DarkOverlay و CountdownText
        if(darkOverlay != null) darkOverlay.SetActive(true);
        countdownText.gameObject.SetActive(true);

        // اطمینان از اینکه CountdownText بالاتر از همه UIها باشد
        countdownText.transform.SetAsLastSibling();

        for (int i = 3; i > 0; i--)
        {
            countdownText.text = i.ToString();

            // پخش صدای شمارش
            if (countClip != null)
                sfxSource.PlayOneShot(countClip);

            yield return new WaitForSeconds(1f);
        }

        countdownText.text = "GO!";
        if (goClip != null)
            sfxSource.PlayOneShot(goClip);

        yield return new WaitForSeconds(1f);

        // مخفی کردن Overlay و Text
        countdownText.gameObject.SetActive(false);
        if (darkOverlay != null) darkOverlay.SetActive(false);

        // بارگذاری Scene بازی
        SceneManager.LoadScene(sceneToLoad);
    }
}
