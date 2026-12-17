using System;
using UnityEngine;
namespace AikoSurvival {
 [Serializable] public class WorldSaveData { public float px,py,pz; public int wood,stone,fiber; }
 public sealed class WorldSave : MonoBehaviour {
  private const string Key="AIKO3D_SAVE_V1";private Inventory inventory;
  private void Awake(){inventory=GetComponent<Inventory>();}
  private void Start(){Load();}
  public void Save(){if(inventory==null)return;var p=transform.position;var d=new WorldSaveData{px=p.x,py=p.y,pz=p.z,wood=inventory.Count(ResourceType.Wood),stone=inventory.Count(ResourceType.Stone),fiber=inventory.Count(ResourceType.Fiber)};PlayerPrefs.SetString(Key,JsonUtility.ToJson(d));PlayerPrefs.Save();}
  public bool Load(){if(!PlayerPrefs.HasKey(Key)||inventory==null)return false;var d=JsonUtility.FromJson<WorldSaveData>(PlayerPrefs.GetString(Key));if(d==null)return false;transform.position=new Vector3(d.px,d.py,d.pz);inventory.Add(ResourceType.Wood,d.wood);inventory.Add(ResourceType.Stone,d.stone);inventory.Add(ResourceType.Fiber,d.fiber);return true;}
  private void OnApplicationPause(bool pause){if(pause)Save();}
  private void OnApplicationQuit(){Save();}
 }
}