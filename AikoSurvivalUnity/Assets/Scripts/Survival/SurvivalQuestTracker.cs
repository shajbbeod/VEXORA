using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalQuestTracker : MonoBehaviour {
  private const string SaveKey="Aiko_QuestStage";
  private const string WoodKey="Aiko_QuestWood";
  private const string StoneKey="Aiko_QuestStone";
  private const string CrystalKey="Aiko_QuestCrystal";
  private int stage;
  private int woodProgress,stoneProgress,crystalProgress;
  private string notice="";
  private float noticeUntil;
  private void Awake(){stage=Mathf.Clamp(PlayerPrefs.GetInt(SaveKey,0),0,5);woodProgress=PlayerPrefs.GetInt(WoodKey,0);stoneProgress=PlayerPrefs.GetInt(StoneKey,0);crystalProgress=PlayerPrefs.GetInt(CrystalKey,0);}
  private void Update(){if(stage==3&&Vector3.Distance(transform.position,new Vector3(20f,0f,-29f))<10f)CompleteStage("Cueva descubierta",ResourceType.Iron,2);}
  public void RegisterGather(ResourceType type,int amount){
   if(amount<=0)return;
   if(stage==0){if(type==ResourceType.Wood)woodProgress+=amount;if(type==ResourceType.Stone)stoneProgress+=amount;PlayerPrefs.SetInt(WoodKey,woodProgress);PlayerPrefs.SetInt(StoneKey,stoneProgress);PlayerPrefs.Save();if(woodProgress>=5&&stoneProgress>=3)CompleteStage("Refugio preparado",ResourceType.Wood,4);}
   else if(stage==4&&type==ResourceType.Crystal){crystalProgress+=amount;PlayerPrefs.SetInt(CrystalKey,crystalProgress);PlayerPrefs.Save();if(crystalProgress>=3)CompleteStage("Minerales raros encontrados",ResourceType.Crystal,3);}
  }
  public void RegisterCraft(){
   if(stage==1)CompleteStage("Primera herramienta",ResourceType.Stone,5);
  }
  public void RegisterEnemyDefeated(bool boss){
   if(stage==2&&!boss)CompleteStage("Primera amenaza superada",ResourceType.Crystal,2);
   else if(stage==2&&boss)CompleteStage("Jefe derrotado",ResourceType.Crystal,5);
  }
  private void CompleteStage(string title,ResourceType reward,int amount){
   stage=Mathf.Min(5,stage+1);if(stage>0){woodProgress=0;stoneProgress=0;PlayerPrefs.SetInt(WoodKey,0);PlayerPrefs.SetInt(StoneKey,0);}var inventory=GetComponent<Inventory>();if(inventory!=null)inventory.Add(reward,amount);
   PlayerPrefs.SetInt(SaveKey,stage);PlayerPrefs.Save();notice=title+" — recompensa: "+amount+" "+reward;noticeUntil=Time.time+5f;
  }
  private void OnGUI(){
   GUI.depth=2;float width=Mathf.Min(300f,Screen.width*.72f);float x=12f;float y=12f;
   GUI.Box(new Rect(x,y,width,(stage==0||stage==4)?94f:76f),"");
   GUI.Label(new Rect(x+10f,y+7f,width-20f,22f),"<b>OBJETIVO DE SUPERVIVENCIA</b>");
   string task=stage==0?"Recolecta madera (5) y piedra (3)":stage==1?"Fabrica tu primera herramienta":stage==2?"Derrota a un enemigo":stage==3?"Explora la cueva del norte":stage==4?"Recolecta 3 cristales en la cueva":"Explorador superviviente: campaña inicial completada";
   GUI.Label(new Rect(x+10f,y+32f,width-20f,22f),task);
   if(stage==0)GUI.Label(new Rect(x+10f,y+56f,width-20f,22f),"Madera "+Mathf.Min(woodProgress,5)+"/5  |  Piedra "+Mathf.Min(stoneProgress,3)+"/3");
   if(stage==4)GUI.Label(new Rect(x+10f,y+56f,width-20f,22f),"Cristales "+Mathf.Min(crystalProgress,3)+"/3");
   if(Time.time<noticeUntil)GUI.Box(new Rect(x,y+((stage==0||stage==4)?102f:84f),width,42f),notice);
  }
 }
}