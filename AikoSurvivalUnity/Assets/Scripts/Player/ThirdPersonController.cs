using UnityEngine;

namespace AikoSurvival
{
    [RequireComponent(typeof(CharacterController))]
    public sealed class ThirdPersonController : MonoBehaviour
    {
        [Header("Movement")]
        [SerializeField] private float moveSpeed = 4.2f;
        [SerializeField] private float runSpeed = 6.2f;
        [SerializeField] private float rotationSpeed = 12f;
        [SerializeField] private float gravity = -22f;
        [SerializeField] private float jumpHeight = 1.15f;
        [Header("Dodge")]
        [SerializeField] private float dodgeSpeed = 10.5f;
        [SerializeField] private float dodgeDuration = 0.22f;
        [SerializeField] private float dodgeCooldown = 0.85f;
        [SerializeField] private float dodgeStaminaCost = 25f;
        [SerializeField] private Transform cameraTransform;
        private CharacterController characterController;
        private SurvivalVitals vitals;
        private Vector3 verticalVelocity;
        private Vector2 moveInput;
        private bool runHeld;
        private bool jumpQueued;
        private Vector3 dodgeDirection;
        private float dodgeTimer;
        private float nextDodgeTime;
        public Vector2 MoveInput { get => moveInput; set => moveInput = Vector2.ClampMagnitude(value, 1f); }
        public bool RunHeld { get => runHeld; set => runHeld = value; }
        public void QueueJump() => jumpQueued = true;
        public bool TryDodge()
        {
            if ((vitals != null && vitals.IsDead) || Time.time < nextDodgeTime || dodgeTimer > 0f) return false;
            if (vitals != null && !vitals.TrySpendStamina(dodgeStaminaCost)) return false;
            Vector3 forward = cameraTransform != null ? cameraTransform.forward : transform.forward;
            Vector3 right = cameraTransform != null ? cameraTransform.right : transform.right;
            forward.y = 0f; right.y = 0f; forward.Normalize(); right.Normalize();
            Vector3 inputDirection = forward * moveInput.y + right * moveInput.x;
            dodgeDirection = inputDirection.sqrMagnitude > 0.01f ? inputDirection.normalized : transform.forward;
            dodgeTimer = dodgeDuration;
            nextDodgeTime = Time.time + dodgeCooldown;
            return true;
        }
        private void Awake()
        {
            characterController = GetComponent<CharacterController>();
            vitals = GetComponent<SurvivalVitals>();
            if (cameraTransform == null && Camera.main != null) cameraTransform = Camera.main.transform;
        }
        private void Update()
        {
            if (vitals != null && vitals.IsDead)
            {
                MoveInput = Vector2.zero;
                RunHeld = false;
                jumpQueued = false;
                verticalVelocity = Vector3.zero;
                return;
            }
            // The bootstrap creates the player before it creates/fetches the main camera.
            // Resolve the camera lazily so movement is camera-relative after world startup.
            if (cameraTransform == null && Camera.main != null)
                cameraTransform = Camera.main.transform;
#if UNITY_EDITOR || UNITY_STANDALONE
            MoveInput = new Vector2(Input.GetAxisRaw("Horizontal"), Input.GetAxisRaw("Vertical"));
            RunHeld = Input.GetKey(KeyCode.LeftShift);
            if (Input.GetButtonDown("Jump")) QueueJump();
#endif
            Vector3 forward = cameraTransform != null ? cameraTransform.forward : transform.forward;
            Vector3 right = cameraTransform != null ? cameraTransform.right : transform.right;
            forward.y = 0f; right.y = 0f; forward.Normalize(); right.Normalize();
            Vector3 direction = Vector3.ClampMagnitude(forward * moveInput.y + right * moveInput.x, 1f);
            dodgeTimer = Mathf.Max(0f, dodgeTimer - Time.deltaTime);
            if (direction.sqrMagnitude > 0.001f)
            {
                Quaternion targetRotation = Quaternion.LookRotation(direction, Vector3.up);
                transform.rotation = Quaternion.Slerp(transform.rotation, targetRotation, rotationSpeed * Time.deltaTime);
            }
            if (characterController.isGrounded && verticalVelocity.y < 0f) verticalVelocity.y = -2f;
            if (jumpQueued && characterController.isGrounded) verticalVelocity.y = Mathf.Sqrt(jumpHeight * -2f * gravity);
            jumpQueued = false;
            verticalVelocity.y += gravity * Time.deltaTime;
            bool canRun = runHeld && moveInput.sqrMagnitude > 0.05f && (vitals == null || vitals.Stamina > 0.1f);
            float speed = canRun ? runSpeed : moveSpeed;
            Vector3 dodgeVelocity = dodgeTimer > 0f ? dodgeDirection * dodgeSpeed : Vector3.zero;
            characterController.Move((direction * speed + dodgeVelocity + verticalVelocity) * Time.deltaTime);
        }
    }
}
