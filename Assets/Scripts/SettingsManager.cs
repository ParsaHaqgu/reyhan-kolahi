using UnityEngine;
using UnityEngine.UI;

public class SettingsManager : MonoBehaviour
{
    [Header("UI Elements")]
    public GameObject settingsPanel;
    public GameObject darkOverlay;
    public Toggle toggleMusic;
    public Toggle toggleSound;
    public Slider sliderVolume;
    public Button btnClose;
    public Button btnExit;

    [Header("Audio Sources")]
    public AudioSource musicSource;
    public AudioSource sfxSource;

    private void Start()
    {
        // غیر فعال کردن Overlay و Panel در ابتدا
        settingsPanel.SetActive(false);
        if(darkOverlay != null) darkOverlay.SetActive(false);

        // بارگذاری تنظیمات
        toggleMusic.isOn = PlayerPrefs.GetInt("MusicOn", 1) == 1;
        toggleSound.isOn = PlayerPrefs.GetInt("SoundOn", 1) == 1;
        sliderVolume.value = PlayerPrefs.GetFloat("Volume", 1f);

        ApplySettings();

        // اضافه کردن Event
        toggleMusic.onValueChanged.AddListener(delegate { ToggleMusic(toggleMusic.isOn); });
        toggleSound.onValueChanged.AddListener(delegate { ToggleSound(toggleSound.isOn); });
        sliderVolume.onValueChanged.AddListener(delegate { ChangeVolume(sliderVolume.value); });
        btnClose.onClick.AddListener(CloseSettings);
        btnExit.onClick.AddListener(QuitGame);
    }

    public void OpenSettings()
    {
        if(darkOverlay != null) darkOverlay.SetActive(true);
        settingsPanel.SetActive(true);
    }

    public void CloseSettings()
    {
        settingsPanel.SetActive(false);
        if(darkOverlay != null) darkOverlay.SetActive(false);
    }

    private void ToggleMusic(bool isOn)
    {
        if(musicSource != null) musicSource.mute = !isOn;
        PlayerPrefs.SetInt("MusicOn", isOn ? 1 : 0);
    }

    private void ToggleSound(bool isOn)
    {
        if(sfxSource != null) sfxSource.mute = !isOn;
        PlayerPrefs.SetInt("SoundOn", isOn ? 1 : 0);
    }

    private void ChangeVolume(float value)
    {
        if(musicSource != null) musicSource.volume = value;
        if(sfxSource != null) sfxSource.volume = value;
        PlayerPrefs.SetFloat("Volume", value);
    }

    private void ApplySettings()
    {
        ToggleMusic(toggleMusic.isOn);
        ToggleSound(toggleSound.isOn);
        ChangeVolume(sliderVolume.value);
    }

    private void QuitGame()
    {
        #if UNITY_EDITOR
            UnityEditor.EditorApplication.isPlaying = false;
        #else
            Application.Quit();
        #endif
    }
}

