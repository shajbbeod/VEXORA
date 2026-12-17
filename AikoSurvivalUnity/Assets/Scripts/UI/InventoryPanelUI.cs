using UnityEngine;
using UnityEngine.UI;
namespace AikoSurvival {
 public sealed class InventoryPanelUI : MonoBehaviour {
  private GameObject panel; private Text contents; private Inventory inventory;
  private void Start(){inventory=FindObjectOfType<Inventory>();Build();}
  private void Build(){
   var root=new GameObject("Inventory Panel",typeof(RectTransform),typeof(Image));root.transform.SetParent(transform,false);panel=root;
   var rt=root.GetComponent<RectTransform>();rt.anchorMin=new Vector2(.5f,.5f);rt.anchorMax=new Vector2(.5f,.5f);rt.pivot=new Vector2(.5f,.5f);rt.sizeDelta=new Vector2(620,520);root.GetComponent<Image>().color=new Color(.035f,.055f,.09f,.94f);
   var title=MakeText(root.transform,"INVENTARIO",30,FontStyle.Bold,new Vector2(0,135),new Vector2(500,55));
   contents=MakeText(root.transform,"",20,FontStyle.Normal,new Vector2(0,-5),new Vector2(560,390));
   var hint=MakeText(root.transform,"Toca INVENTARIO para cerrar",18,FontStyle.Italic,new Vector2(0,-145),new Vector2(500,40));
   panel.SetActive(false);Refresh();
  }
  private Text MakeText(Transform parent,string value,int size,FontStyle style,Vector2 pos,Vector2 dimensions){
   var go=new GameObject("Text",typeof(RectTransform),typeof(Text));go.transform.SetParent(parent,false);var rt=go.GetComponent<RectTransform>();rt.anchorMin=new Vector2(.5f,.5f);rt.anchorMax=new Vector2(.5f,.5f);rt.anchoredPosition=pos;rt.sizeDelta=dimensions;var t=go.GetComponent<Text>();t.font=Resources.GetBuiltinResource<Font>("Arial.ttf");t.text=value;t.fontSize=size;t.fontStyle=style;t.alignment=TextAnchor.MiddleCenter;t.color=Color.white;return t;
  }
  public void Toggle(){if(panel==null)return;panel.SetActive(!panel.activeSelf);Refresh();}
  private void Update(){if(panel!=null&&panel.activeSelf)Refresh();}
  private void Refresh(){if(contents==null||inventory==null)return;contents.text="MADERA     "+inventory.Count(ResourceType.Wood)+"\n\nPIEDRA      "+inventory.Count(ResourceType.Stone)+"\n\nFIBRA          "+inventory.Count(ResourceType.Fiber)+"\n\nBAYAS          "+inventory.Count(ResourceType.Berries)+"\n\nAGUA            "+inventory.Count(ResourceType.Water)+"\n\nHIERRO          "+inventory.Count(ResourceType.Iron)+"\n\nCRISTAL         "+inventory.Count(ResourceType.Crystal)+"\n\nHERRAMIENTAS\nHacha: "+inventory.Count(CraftedItem.Axe)+"   Pico: "+inventory.Count(CraftedItem.Pickaxe)+"\nHacha hierro: "+inventory.Count(CraftedItem.IronAxe)+"   Pico hierro: "+inventory.Count(CraftedItem.IronPickaxe)+"\nFogatas: "+inventory.Count(CraftedItem.Campfire)+"\nEspadas: "+inventory.Count(CraftedItem.Sword)+"\nEspadas de cristal: "+inventory.Count(CraftedItem.CrystalBlade);}
 }
}