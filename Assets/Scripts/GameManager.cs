using UnityEngine;
using TMPro;
using UnityEngine.SceneManagement;
using System.Collections;

public class GameManager : MonoBehaviour
{
    public static GameManager Instance;

    [Header("UI")]
    public TextMeshProUGUI scoreText;
    public TextMeshProUGUI livesText;
    public TextMeshProUGUI levelText;
    public GameObject gameOverPanel;
    public TextMeshProUGUI finalScoreText;

    [Header("Game Variables")]
    public int score = 0;
    public int lives = 3;
    public int level = 1;

    [Header("Backgrounds")]
    public GameObject BG_Level1;
    public GameObject BG_Level2;
    public GameObject BG_Level3;

    [Header("References")]
    public BallController ball;  // ارجاع به توپ در Scene Game

    [Header("Audio")]
    public AudioSource bgMusic;
    public AudioClip levelUpClip;
    public AudioClip gameOverClip;

    private void Awake()
    {
        if (Instance == null) Instance = this;
        else Destroy(gameObject);
    }

    private void Start()
    {
        if (gameOverPanel != null) gameOverPanel.SetActive(false);
        if (levelText != null) levelText.gameObject.SetActive(false);

        score = 0;
        lives = 3;
        level = 1;

        UpdateUI();
        SetBackground(level);

        if (bgMusic != null) bgMusic.Play();
    }

    public void AddScore(int amount)
    {
        if (Time.timeScale == 0) return;
        score += amount;
        CheckLevelUp();
        UpdateUI();
    }

    public void LoseLife(int amount = 1)
    {
        if (Time.timeScale == 0) return;

        lives -= amount;
        if (lives <= 0)
        {
            lives = 0;
            UpdateUI();
            ShowGameOver();
            return;
        }
        UpdateUI();
    }

    public void GainLife(int amount = 1)
    {
        if (Time.timeScale == 0) return;
        lives += amount;
        UpdateUI();
    }

    private void CheckLevelUp()
    {
        int prevLevel = level;
        level = score / 20 + 1;

        if (prevLevel != level)
        {
            SetBackground(level);
            if (levelUpClip != null)
                AudioSource.PlayClipAtPoint(levelUpClip, Camera.main.transform.position);
        }
    }

    private void SetBackground(int lvl)
    {
        int bgIndex = (score / 40) % 3;

        BG_Level1.SetActive(bgIndex == 0);
        BG_Level2.SetActive(bgIndex == 1);
        BG_Level3.SetActive(bgIndex == 2);

        if (levelText != null)
            StartCoroutine(ShowLevelTextTemporarily(lvl, 1.5f));
    }

    private IEnumerator ShowLevelTextTemporarily(int lvl, float duration)
    {
        levelText.gameObject.SetActive(true);
        levelText.text = "Level " + lvl;
        yield return new WaitForSecondsRealtime(duration);
        levelText.gameObject.SetActive(false);
    }

    private void UpdateUI()
    {
        if (scoreText != null) scoreText.text = score.ToString();
        if (livesText != null) livesText.text = lives.ToString();
    }

    private void ShowGameOver()
    {
        Time.timeScale = 0f;

        if (bgMusic != null) bgMusic.Stop();
        if (gameOverClip != null)
            AudioSource.PlayClipAtPoint(gameOverClip, Camera.main.transform.position);

        if (gameOverPanel != null)
        {
            gameOverPanel.SetActive(true);
            if (finalScoreText != null)
                finalScoreText.text = score.ToString();
        }
    }

    public void RestartGame()
    {
        Time.timeScale = 1f;

        score = 0;
        lives = 3;
        level = 1;
        UpdateUI();
        SetBackground(level);

        if (ball != null)
            ball.ResetBall();

        if (gameOverPanel != null)
            gameOverPanel.SetActive(false);

        if (bgMusic != null)
            bgMusic.Play();
    }

    public void ReturnToMenu()
    {
        Time.timeScale = 1f;
        if (gameOverPanel != null) gameOverPanel.SetActive(false);
        SceneManager.LoadScene("Menu");
    }

    // -------------------------------
    // تابع جدید برای تغییر توپ
    // -------------------------------
    public void SetBall(string ballName)
    {
        if (ball != null)
        {
            ball.SetSprite(ballName);  // BallController باید این تابع را داشته باشد
        }
        else
        {
            Debug.LogWarning("Ball reference is null!");
        }
    }
}
