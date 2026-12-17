using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalQuestTracker : MonoBehaviour {
  private const string SaveKey="Aiko_QuestStage";
  private int stage;
  private int woodProgress,stoneProgress;
  private string notice="";
  private float noticeUntil;
  private void Awake(){stage=Mathf.Clamp(PlayerPrefs.GetInt(SaveKey,0),0,3);}
  public void RegisterGather(ResourceType type,int amount){
   if(stage!=0||amount<=0)return;
   if(type==ResourceType.Wood)woodProgress+=amount;
   if(type==ResourceType.Stone)stoneProgress+=amount;
   if(woodProgress>=5&&stoneProgress>=3)CompleteStage("Refugio preparado",ResourceType.Wood,4);
  }
  public void RegisterCraft(){
   if(stage==1)CompleteStage("Primera herramienta",ResourceType.Stone,5);
  }
  public void RegisterEnemyDefeated(bool boss){
   if(stage==2&&!boss)CompleteStage("Primera amenaza superada",ResourceType.Crystal,2);
   else if(stage==2&&boss)CompleteStage("Jefe derrotado",ResourceType.Crystal,5);
  }
  private void CompleteStage(string title,ResourceType reward,int amount){
   stage=Mathf.Min(3,stage+1);var inventory=GetComponent<Inventory>();if(inventory!=null)inventory.Add(reward,amount);
   PlayerPrefs.SetInt(SaveKey,stage);PlayerPrefs.Save();notice=title+" — recompensa: "+amount+" "+reward;noticeUntil=Time.time+5f;
  }
  private void OnGUI(){
   GUI.depth=2;float width=Mathf.Min(300f,Screen.width*.72f);float x=12f;float y=12f;
   GUI.Box(new Rect(x,y,width,stage==0?94f:76f),"");
   GUI.Label(new Rect(x+10f,y+7f,width-20f,22f),"<b>OBJETIVO DE SUPERVIVENCIA</b>");
   string task=stage==0?"Recolecta madera (5) y piedra (3)":stage==1?"Fabrica tu primera herramienta":stage==2?"Derrota a un enemigo nocturno":"Explorador superviviente: objetivos iniciales completados";
   GUI.Label(new Rect(x+10f,y+32f,width-20f,22f),task);
   if(stage==0)GUI.Label(new Rect(x+10f,y+56f,width-20f,22f),"Madera "+Mathf.Min(woodProgress,5)+"/5  |  Piedra "+Mathf.Min(stoneProgress,3)+"/3");
   if(Time.time<noticeUntil)GUI.Box(new Rect(x,y+(stage==0?102f:84f),width,42f),notice);
  }
 }
}