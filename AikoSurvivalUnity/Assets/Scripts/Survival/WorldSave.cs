using System;
using UnityEngine;
namespace AikoSurvival {
 [Serializable] public class WorldSaveData { public float px,py,pz,health,stamina,hunger,thirst; public int wood,stone,fiber,axes,pickaxes,campfires,berries,water,iron,crystal,ironAxes,ironPickaxes,swords,crystalBlades; }
 public sealed class WorldSave : MonoBehaviour {
  private const string Key="AIKO3D_SAVE_V1";private Inventory inventory;private SurvivalVitals vitals;
  private void Awake(){inventory=GetComponent<Inventory>();vitals=GetComponent<SurvivalVitals>();}
  private void Start(){Load();}
  public void Save(){if(inventory==null)return;var p=transform.position;var d=new WorldSaveData{px=p.x,py=p.y,pz=p.z,wood=inventory.Count(ResourceType.Wood),stone=inventory.Count(ResourceType.Stone),fiber=inventory.Count(ResourceType.Fiber),axes=inventory.Count(CraftedItem.Axe),pickaxes=inventory.Count(CraftedItem.Pickaxe),campfires=inventory.Count(CraftedItem.Campfire),berries=inventory.Count(ResourceType.Berries),water=inventory.Count(ResourceType.Water),iron=inventory.Count(ResourceType.Iron),crystal=inventory.Count(ResourceType.Crystal),ironAxes=inventory.Count(CraftedItem.IronAxe),ironPickaxes=inventory.Count(CraftedItem.IronPickaxe),swords=inventory.Count(CraftedItem.Sword),crystalBlades=inventory.Count(CraftedItem.CrystalBlade),health=vitals!=null?vitals.Health:100,stamina=vitals!=null?vitals.Stamina:100,hunger=vitals!=null?vitals.Hunger:100,thirst=vitals!=null?vitals.Thirst:100};PlayerPrefs.SetString(Key,JsonUtility.ToJson(d));PlayerPrefs.Save();}
  public bool Load(){if(!PlayerPrefs.HasKey(Key)||inventory==null)return false;var d=JsonUtility.FromJson<WorldSaveData>(PlayerPrefs.GetString(Key));if(d==null)return false;transform.position=new Vector3(d.px,d.py,d.pz);inventory.SetCounts(d.wood,d.stone,d.fiber,d.axes,d.pickaxes,d.campfires,d.berries,d.water,d.iron,d.crystal,d.ironAxes,d.ironPickaxes,d.swords,d.crystalBlades);if(vitals!=null)vitals.SetSurvival(d.health,d.stamina,d.hunger,d.thirst);return true;}
  private void OnApplicationPause(bool pause){if(pause)Save();}
  private void OnApplicationQuit(){Save();}
 }
}