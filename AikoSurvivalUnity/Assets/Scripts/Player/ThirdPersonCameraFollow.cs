using UnityEngine;
namespace AikoSurvival {
 public sealed class ThirdPersonCameraFollow : MonoBehaviour {
  [SerializeField] private Transform target;
  [SerializeField] private Vector3 offset=new Vector3(0f,2.8f,-5.2f);
  [SerializeField] private float followSharpness=10f,lookHeight=1.45f,mouseSensitivity=3f,minPitch=-15f,maxPitch=65f;
  private float yaw,pitch=15f;
  public void SetTarget(Transform newTarget)=>target=newTarget;
  public void AddTouchOrbit(Vector2 delta){yaw+=delta.x;pitch=Mathf.Clamp(pitch-delta.y,minPitch,maxPitch);}
  private void LateUpdate(){if(target==null)return;
#if UNITY_EDITOR || UNITY_STANDALONE
   yaw+=Input.GetAxis("Mouse X")*mouseSensitivity;pitch-=Input.GetAxis("Mouse Y")*mouseSensitivity;pitch=Mathf.Clamp(pitch,minPitch,maxPitch);
#endif
   Quaternion orbit=Quaternion.Euler(pitch,yaw,0f);Vector3 desired=target.position+orbit*offset;float blend=1f-Mathf.Exp(-followSharpness*Time.deltaTime);transform.position=Vector3.Lerp(transform.position,desired,blend);transform.rotation=Quaternion.LookRotation(target.position+Vector3.up*lookHeight-transform.position,Vector3.up);
  }
 }
}