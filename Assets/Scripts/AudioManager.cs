using UnityEngine;

public class AudioManager : MonoBehaviour
{
    public static AudioManager Instance;

    [Header("Sources")]
    public AudioSource musicSource;  // این باید کامپوننت AudioSource باشد، نه Clip
    public AudioSource sfxSource;

    [Header("Clips")]
    public AudioClip backgroundMusic; // این Clip موزیک پس زمینه است
    public AudioClip gameOverClip;
    public AudioClip hitClip;
    public AudioClip powerUpClip;
    public AudioClip levelUpClip;

    private void Awake()
    {
        if (Instance == null)
        {
            Instance = this;
            DontDestroyOnLoad(gameObject);

            if (musicSource == null)
                musicSource = gameObject.AddComponent<AudioSource>();
            musicSource.loop = true;

            if (sfxSource == null)
                sfxSource = gameObject.AddComponent<AudioSource>();

            // اگر Inspector BackgroundMusic اختصاص داده شده، پخش شود
            if (backgroundMusic != null)
            {
                musicSource.clip = backgroundMusic;
                musicSource.Play();
            }
        }
        else
        {
            Destroy(gameObject);
        }
    }

    public void PlayMusic(AudioClip clip)
    {
        if (musicSource.clip != clip)
        {
            musicSource.clip = clip;
            musicSource.Play();
        }
    }

    public void PlaySFX(AudioClip clip)
    {
        if (clip != null)
            sfxSource.PlayOneShot(clip);
    }
}
