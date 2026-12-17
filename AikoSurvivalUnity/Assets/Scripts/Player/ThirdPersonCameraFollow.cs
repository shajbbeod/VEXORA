using UnityEngine;

namespace AikoSurvival
{
    public sealed class ThirdPersonCameraFollow : MonoBehaviour
    {
        [SerializeField] private Transform target;
        [SerializeField] private Vector3 offset = new Vector3(0f, 2.8f, -5.2f);
        [SerializeField] private float followSharpness = 10f;
        [SerializeField] private float lookHeight = 1.45f;
        [SerializeField] private float mouseSensitivity = 3f;
        [SerializeField] private float minPitch = -15f;
        [SerializeField] private float maxPitch = 65f;
        private float yaw;
        private float pitch = 15f;
        public void SetTarget(Transform newTarget) => target = newTarget;
        private void LateUpdate()
        {
            if (target == null) return;
#if UNITY_EDITOR || UNITY_STANDALONE
            yaw += Input.GetAxis("Mouse X") * mouseSensitivity;
            pitch -= Input.GetAxis("Mouse Y") * mouseSensitivity;
            pitch = Mathf.Clamp(pitch, minPitch, maxPitch);
#endif
            Quaternion orbit = Quaternion.Euler(pitch, yaw, 0f);
            Vector3 desiredPosition = target.position + orbit * offset;
            float blend = 1f - Mathf.Exp(-followSharpness * Time.deltaTime);
            transform.position = Vector3.Lerp(transform.position, desiredPosition, blend);
            transform.rotation = Quaternion.LookRotation(target.position + Vector3.up * lookHeight - transform.position, Vector3.up);
        }
    }
}
