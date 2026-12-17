using UnityEngine;
using UnityEngine.UI;
namespace AikoSurvival {
 public sealed class EnemyHealthBar : MonoBehaviour {
  private EnemyHealth health; private RectTransform root; private Image fill; private Camera viewCamera;
  private void Awake(){
   health=GetComponentInParent<EnemyHealth>();viewCamera=Camera.main;
   var canvasObject=new GameObject("Enemy health bar",typeof(RectTransform),typeof(Canvas));
   canvasObject.transform.SetParent(transform,false);canvasObject.transform.localPosition=Vector3.up*1.8f;
   var canvas=canvasObject.GetComponent<Canvas>();canvas.renderMode=RenderMode.WorldSpace;canvas.worldCamera=viewCamera;
   root=canvasObject.GetComponent<RectTransform>();root.sizeDelta=new Vector2(115f,13f);root.localScale=Vector3.one*.01f;
   var back=NewImage("Background",root,new Color(.035f,.035f,.045f,.9f));
   back.rectTransform.anchorMin=Vector2.zero;back.rectTransform.anchorMax=Vector2.one;back.rectTransform.offsetMin=Vector2.zero;back.rectTransform.offsetMax=Vector2.zero;
   fill=NewImage("Fill",root,new Color(.2f,.85f,.32f,1f));
   fill.rectTransform.anchorMin=new Vector2(0,0);fill.rectTransform.anchorMax=new Vector2(1,1);fill.rectTransform.offsetMin=new Vector2(.015f,.015f);fill.rectTransform.offsetMax=new Vector2(-.015f,-.015f);
  }
  private Image NewImage(string title,Transform parent,Color color){var go=new GameObject(title,typeof(RectTransform),typeof(Image));go.transform.SetParent(parent,false);var image=go.GetComponent<Image>();image.sprite=Resources.GetBuiltinResource<Sprite>("UI/Skin/UISprite.psd");image.color=color;if(title=="Fill"){image.type=Image.Type.Filled;image.fillMethod=Image.FillMethod.Horizontal;image.fillOrigin=(int)Image.OriginHorizontal.Left;}return image;}
  private void LateUpdate(){
   if(health==null||fill==null)return;
   if(viewCamera==null)viewCamera=Camera.main;
   if(viewCamera!=null)root.rotation=Quaternion.LookRotation(root.position-viewCamera.transform.position);
   fill.fillAmount=health.MaxHealth>0?health.Health/health.MaxHealth:0f;
   fill.color=health.Health/health.MaxHealth<.3f?new Color(1f,.18f,.16f):new Color(.2f,.85f,.32f);
  }
 }
}