using UnityEngine;
using UnityEngine.UI;
using UnityEngine.SceneManagement;

public class PauseMenu : MonoBehaviour
{
    public static PauseMenu Instance;

    [Header("UI Elements")]
    public GameObject pausePanel;
    public GameObject overlay;
    public Button resumeButton;      // ادامه بازی
    public Button restartButton;     // شروع مجدد
    public Button mainMenuButton;    // بازگشت به منو
    public Button closeButton;       // فقط بستن پنل
    public Button pauseButton;       // دکمه‌ای که پنل Pause را باز می‌کند

    private void Awake()
    {
        if (Instance == null) Instance = this;
        else Destroy(gameObject);

        if (pausePanel != null) pausePanel.SetActive(false);
        if (overlay != null) overlay.SetActive(false);
    }

    private void Start()
    {
        if (resumeButton != null) resumeButton.onClick.AddListener(ResumeGame);
        if (restartButton != null) restartButton.onClick.AddListener(RestartGame);
        if (mainMenuButton != null) mainMenuButton.onClick.AddListener(ReturnToMainMenu);
        if (closeButton != null) closeButton.onClick.AddListener(ClosePausePanel);
        if (pauseButton != null) pauseButton.onClick.AddListener(ShowPause);
    }

    public void ShowPause()
    {
        if (pausePanel != null) pausePanel.SetActive(true);
        if (overlay != null) overlay.SetActive(true);
        Time.timeScale = 0f; // توقف بازی
    }

    public void ResumeGame()
    {
        // فقط بازی ادامه پیدا کند
        if (pausePanel != null) pausePanel.SetActive(false);
        if (overlay != null) overlay.SetActive(false);
        Time.timeScale = 1f; // ادامه بازی
    }

    public void RestartGame()
    {
        GameManager.Instance?.RestartGame();
        ResumeGame(); // بعد از ری‌استارت، بازی ادامه پیدا کند
    }

    public void ReturnToMainMenu()
    {
        GameManager.Instance?.ReturnToMenu();
        ClosePausePanel();
    }

    public void ClosePausePanel()
    {
        // فقط پنل بسته شود، بازی ادامه پیدا کند
        if (pausePanel != null) pausePanel.SetActive(false);
        if (overlay != null) overlay.SetActive(false);
        Time.timeScale = 1f;
    }
}
