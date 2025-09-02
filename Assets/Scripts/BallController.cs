using UnityEngine;

public class BallController : MonoBehaviour
{
    public static BallController Instance;

    private Rigidbody2D rb;
    private Vector3 initialPosition;
    private bool isDragging = false;
    private Vector3 touchOffset;

    [Header("Ball Settings")]
    public float jumpForce = 10f;       // پرش بیشتر
    public float moveSpeed = 5f;        // سرعت حرکت چپ و راست
    public AudioClip jumpSound;
    private AudioSource audioSource;

    [Header("Ball Sprite")]
    public SpriteRenderer spriteRenderer;  // اضافه شد برای تغییر Sprite در Shop

    private void Awake()
    {
        if(Instance == null) Instance = this;
        else Destroy(gameObject);

        rb = GetComponent<Rigidbody2D>();
        initialPosition = transform.position;
        audioSource = GetComponent<AudioSource>();

        if(spriteRenderer == null)
            spriteRenderer = GetComponent<SpriteRenderer>();
    }

    private void Update()
    {
        // حرکت چپ و راست روی کامپیوتر
        #if UNITY_EDITOR || UNITY_STANDALONE
        float h = Input.GetAxis("Horizontal"); // -1 تا 1
        rb.velocity = new Vector2(h * moveSpeed, rb.velocity.y);

        if(Input.GetKeyDown(KeyCode.Space))
        {
            Jump();
        }
        #endif

        // لمس و درگ موبایل
        #if UNITY_ANDROID || UNITY_IOS
        if(Input.touchCount > 0)
        {
            Touch touch = Input.GetTouch(0);
            Vector3 touchPos = Camera.main.ScreenToWorldPoint(touch.position);
            touchPos.z = 0;

            if(touch.phase == TouchPhase.Began)
            {
                if(Vector3.Distance(transform.position, touchPos) < 1f)
                {
                    isDragging = true;
                    touchOffset = transform.position - touchPos;
                }
            }
            else if(touch.phase == TouchPhase.Moved && isDragging)
            {
                transform.position = touchPos + touchOffset;
            }
            else if(touch.phase == TouchPhase.Ended)
            {
                if(isDragging) Jump();
                isDragging = false;
            }
        }
        #endif
    }

    public void Jump()
    {
        rb.velocity = new Vector2(rb.velocity.x, 0); // پاک کردن سرعت عمودی قبل از پرش
        rb.AddForce(Vector2.up * jumpForce, ForceMode2D.Impulse);

        if(audioSource && jumpSound)
            audioSource.PlayOneShot(jumpSound);

        GameManager.Instance?.AddScore(2); // امتیاز هر پرش
    }

    private void OnCollisionEnter2D(Collision2D collision)
    {
        if(collision.gameObject.CompareTag("Ground"))
        {
            GameManager.Instance?.LoseLife(1); // کم کردن جون
        }
    }

    public void ResetBall()
    {
        transform.position = initialPosition;
        rb.velocity = Vector2.zero;
    }

    // -------------------------------
    // تابع جدید برای تغییر Sprite توپ
    // -------------------------------
    public void SetSprite(string ballName)
    {
        if(spriteRenderer != null)
        {
            Sprite newSprite = Resources.Load<Sprite>("Art/Ball/" + ballName);
            if(newSprite != null)
                spriteRenderer.sprite = newSprite;
            else
                Debug.LogWarning("Sprite not found: " + ballName);
        }
    }
}
