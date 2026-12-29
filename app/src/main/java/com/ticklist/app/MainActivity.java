package com.ticklist.app;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
  JSONObject state; LinearLayout root,body; String tab="Lists",active="";
  final String PREF="ticklist_data",KEY="state";
  int green=Color.rgb(40,122,88),ink=Color.rgb(35,40,37);
  public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.rgb(247,248,246));load();seed();render();}
  JSONObject obj(){return new JSONObject();} JSONArray arr(){return new JSONArray();}
  void load(){try{state=new JSONObject(getSharedPreferences(PREF,0).getString(KEY,"{}"));}catch(Exception e){state=obj();}}
  void save(){getSharedPreferences(PREF,0).edit().putString(KEY,state.toString()).apply();}
  JSONArray data(String k){JSONArray a=state.optJSONArray(k);if(a==null){a=arr();try{state.put(k,a);}catch(Exception e){}}return a;}
  JSONObject newList(String name){JSONObject o=obj();try{o.put("id",UUID.randomUUID().toString());o.put("name",name);o.put("items",arr());}catch(Exception e){}return o;}
  void seed(){if(state.optBoolean("seeded"))return;try{String[][] ts={{"Travel packing","Clothes","Toothbrush","Phone charger","Wallet","ID / documents"},{"Before leaving home","Lock main door","Check windows","Switch off lights","Turn off gas"},{"Groceries","Milk","Eggs","Bread","Rice","Vegetables"}};for(String[] t:ts){JSONObject l=newList(t[0]);for(int i=1;i<t.length;i++)l.getJSONArray("items").put(newItem(t[i]));data("templates").put(l);}state.put("seeded",true);save();}catch(Exception e){}}
  JSONObject newItem(String s){JSONObject o=obj();try{o.put("name",s);o.put("done",false);}catch(Exception e){}return o;}
  TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);return t;}
  void render(){root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xfff7f8f6);setContentView(root);TextView brand=label("✓ TickList",20,green,true);brand.setPadding(20,22,16,12);root.addView(brand);TextView title=label(tab,28,ink,true);title.setPadding(20,6,16,14);root.addView(title);ScrollView sc=new ScrollView(this);body=new LinearLayout(this);body.setPadding(16,0,16,16);body.setOrientation(1);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    if(tab.equals("Lists")){JSONArray a=data("lists");for(int i=0;i<a.length();i++){JSONObject l=a.optJSONObject(i);button(l.optString("name")+"  ·  "+progress(l),()->{active=l.optString("id");detail(l);});}button("+ New checklist",()->nameDialog("New checklist",n->{JSONObject l=newList(n);data("lists").put(l);save();render();}));}
    else if(tab.equals("Templates")){JSONArray a=data("templates");for(int i=0;i<a.length();i++){JSONObject t=a.optJSONObject(i);button(t.optString("name")+"  ·  Start",()->{JSONObject l=newList(t.optString("name"));JSONArray src=t.optJSONArray("items");for(int j=0;j<src.length();j++)l.optJSONArray("items").put(newItem(src.optJSONObject(j).optString("name")));data("lists").put(l);save();tab="Lists";render();});}}
    else {JSONArray a=data("history");for(int i=0;i<a.length();i++)button(a.optJSONObject(i).optString("name"),()->{});}
    LinearLayout nav=new LinearLayout(this);nav.setBackgroundColor(Color.WHITE);for(String n:new String[]{"Lists","Templates","History"}){TextView b=label(n,14,tab.equals(n)?green:ink,true);b.setGravity(Gravity.CENTER);nav.addView(b,new LinearLayout.LayoutParams(0,56,1));b.setOnClickListener(v->{tab=n;render();});}root.addView(nav);}
  String progress(JSONObject l){JSONArray a=l.optJSONArray("items");int d=0;for(int i=0;i<a.length();i++)if(a.optJSONObject(i).optBoolean("done"))d++;return d+"/"+a.length();}
  void button(String s,Runnable r){TextView b=label(s,16,ink,true);b.setBackgroundColor(Color.WHITE);b.setPadding(16,18,12,18);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=8;body.addView(b,p);b.setOnClickListener(v->r.run());}
  void detail(JSONObject l){root.removeAllViews();TextView back=label("‹ Back",16,green,true);back.setPadding(18,18,18,12);root.addView(back);back.setOnClickListener(v->render());TextView title=label(l.optString("name"),26,ink,true);title.setPadding(18,8,18,12);root.addView(title);body=new LinearLayout(this);body.setOrientation(1);body.setPadding(16,8,16,16);ScrollView sc=new ScrollView(this);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));JSONArray items=l.optJSONArray("items");for(int i=0;i<items.length();i++){JSONObject it=items.optJSONObject(i);CheckBox c=new CheckBox(this);c.setText(it.optString("name"));c.setTextSize(16);c.setChecked(it.optBoolean("done"));body.addView(c);c.setOnCheckedChangeListener((v,on)->{try{it.put("done",on);save();}catch(Exception e){}});}button("+ Add item",()->nameDialog("Add item",n->{items.put(newItem(n));save();detail(l);}));button("Complete checklist",()->{data("history").put(l);JSONArray next=arr();JSONArray all=data("lists");for(int i=0;i<all.length();i++)if(!all.optJSONObject(i).optString("id").equals(l.optString("id")))next.put(all.optJSONObject(i));try{state.put("lists",next);}catch(Exception e){}save();tab="History";render();});}
  interface NameResult{void done(String n);}
  void nameDialog(String title,NameResult cb){EditText e=new EditText(this);new AlertDialog.Builder(this).setTitle(title).setView(e).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{String s=e.getText().toString().trim();if(!s.isEmpty())cb.done(s);}).show();}
}