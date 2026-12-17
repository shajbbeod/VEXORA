using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalHUD : MonoBehaviour {
  private SurvivalVitals vitals;\n  private Inventory inventory;
  private GUIStyle titleStyle,barStyle;
  private Texture2D healthTexture,staminaTexture,backgroundTexture;
  private void Start(){vitals=FindObjectOfType<SurvivalVitals>();inventory=FindObjectOfType<Inventory>();healthTexture=MakeTexture(new Color(.78f,.18f,.16f));staminaTexture=MakeTexture(new Color(.2f,.68f,.3f));backgroundTexture=MakeTexture(new Color(0,0,0,.62f));}
  private Texture2D MakeTexture(Color color){var t=new Texture2D(1,1);t.SetPixel(0,0,color);t.Apply();return t;}
  private void EnsureStyles(){if(titleStyle!=null)return;titleStyle=new GUIStyle(GUI.skin.label){fontSize=Mathf.Max(14,Screen.width/48),fontStyle=FontStyle.Bold,normal={textColor=Color.white}};barStyle=new GUIStyle(GUI.skin.box){normal={background=backgroundTexture},border=new RectOffset(0,0,0,0)};}
  private void DrawBar(float x,float y,float width,float height,float value,Texture2D fill,string label){GUI.DrawTexture(new Rect(x,y,width,height),backgroundTexture);GUI.DrawTexture(new Rect(x+2,y+2,(width-4)*Mathf.Clamp01(value),height-4),fill);GUI.Label(new Rect(x+6,y-2,width-12,height+4),label,titleStyle);}
  private void OnGUI(){if(vitals==null)return;EnsureStyles();float w=Mathf.Clamp(Screen.width*.28f,150,260),h=24,x=18,y=18;DrawBar(x,y,w,h,vitals.Health/100f,healthTexture,"SALUD  "+Mathf.CeilToInt(vitals.Health));DrawBar(x,y+h+7,w,h,vitals.Stamina/100f,staminaTexture,"RESISTENCIA  "+Mathf.CeilToInt(vitals.Stamina));if(inventory!=null){float ry=y+(h+7)*2;GUI.Label(new Rect(x,ry,w,28),"MADERA  "+inventory.Count(ResourceType.Wood)+"   PIEDRA  "+inventory.Count(ResourceType.Stone),titleStyle);GUI.Label(new Rect(x,ry+27,w,28),"FIBRA  "+inventory.Count(ResourceType.Fiber),titleStyle);}}
  private void OnDestroy(){if(healthTexture!=null)Destroy(healthTexture);if(staminaTexture!=null)Destroy(staminaTexture);if(backgroundTexture!=null)Destroy(backgroundTexture);}
 }
}