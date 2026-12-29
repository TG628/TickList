package com.ticklist.app;

import android.app.*;
import android.os.Bundle;
import android.os.Build;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREF="ticklist_data", KEY="state";
    private static final int GREEN=0xff267653, DARK=0xff17251e, MUTED=0xff78847c, BG=0xfff4f7f3, WHITE=0xffffffff, LINE=0xffe7ece6;
    private JSONObject state;
    private LinearLayout root, content;
    private String tab="Lists", search="";
    private JSONObject openedList;
    private EditText searchBox;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(WHITE);
        if(Build.VERSION.SDK_INT>=26) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},41);
        load(); seedDefaults(); render();
    }
    private JSONObject object(){return new JSONObject();}
    private JSONArray array(){return new JSONArray();}
    private void load(){try{state=new JSONObject(getSharedPreferences(PREF,0).getString(KEY,"{}"));}catch(Exception e){state=object();}}
    private void save(){getSharedPreferences(PREF,0).edit().putString(KEY,state.toString()).apply();}
    private JSONArray data(String key){JSONArray a=state.optJSONArray(key);if(a==null){a=array();try{state.put(key,a);}catch(Exception ignored){}}return a;}
    private JSONObject makeList(String name,String color){JSONObject o=object();try{o.put("id",UUID.randomUUID().toString());o.put("name",name);o.put("color",color);o.put("items",array());o.put("created",System.currentTimeMillis());o.put("reminder",0);}catch(Exception ignored){}return o;}
    private JSONObject makeItem(String name,int qty){JSONObject o=object();try{o.put("id",UUID.randomUUID().toString());o.put("name",name);o.put("qty",Math.max(1,qty));o.put("done",false);}catch(Exception ignored){}return o;}
    private void seedDefaults(){
        if(state.optBoolean("seeded"))return;
        String[][] templates={{"Travel packing","Clothes","Toothbrush","Phone charger","Wallet","ID / documents","Medicines"},{"Before leaving home","Lock main door","Check windows","Switch off lights","Turn off gas","Unplug appliances"},{"Groceries","Milk","Eggs","Bread","Rice","Vegetables"}};
        String[] colors={"#DDEDE3","#E6E8F7","#F8EBD8"};
        try{for(int i=0;i<templates.length;i++){JSONObject l=makeList(templates[i][0],colors[i]);for(int j=1;j<templates[i].length;j++)l.getJSONArray("items").put(makeItem(templates[i][j],1));data("templates").put(l);}state.put("seeded",true);save();}catch(Exception ignored){}
    }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private GradientDrawable stroke(int color,int radius,int line){GradientDrawable d=bg(color,radius);d.setStroke(dp(1),line);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void gap(LinearLayout p,int h){View v=new View(this);p.addView(v,lp(1,h));}
    private void divider(LinearLayout p){View v=new View(this);v.setBackgroundColor(LINE);LinearLayout.LayoutParams q=lp(-1,1);q.topMargin=dp(8);q.bottomMargin=dp(8);p.addView(v,q);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}

    private void render(){
        openedList=null;
        root=column();root.setBackgroundColor(BG);setContentView(root);
        LinearLayout top=column();pad(top,20,14,20,8);root.addView(top);
        LinearLayout brand=row();TextView mark=text("✓",21,WHITE,true);mark.setGravity(Gravity.CENTER);mark.setBackground(bg(GREEN,12));brand.addView(mark,lp(38,38));
        LinearLayout brandText=column();pad(brandText,10,0,0,0);brandText.addView(text("TickList",19,DARK,true));brandText.addView(text("Simple lists. Clear mind.",11,MUTED,false));brand.addView(brandText,new LinearLayout.LayoutParams(0,-2,1));
        TextView add=text("+",28,GREEN,false);add.setGravity(Gravity.CENTER);add.setBackground(stroke(WHITE,14,LINE));brand.addView(add,lp(42,42));add.setOnClickListener(v->createListDialog());
        top.addView(brand);
        if(tab.equals("Lists"))renderLists(top);
        else if(tab.equals("Templates"))renderTemplates(top);
        else renderHistory(top);
        LinearLayout nav=row();nav.setBackgroundColor(WHITE);nav.setElevation(dp(12));String[] names={"Lists","Templates","History"};String[] icons={"☷","▦","↺"};
        for(int i=0;i<names.length;i++){final String n=names[i];LinearLayout item=column();item.setGravity(Gravity.CENTER);TextView ic=text(icons[i],19,tab.equals(n)?GREEN:MUTED,true);ic.setGravity(Gravity.CENTER);TextView tx=text(n,11,tab.equals(n)?GREEN:MUTED,tab.equals(n));tx.setGravity(Gravity.CENTER);item.addView(ic);item.addView(tx);nav.addView(item,new LinearLayout.LayoutParams(0,dp(58),1));item.setOnClickListener(v->{tab=n;search="";render();});}
        root.addView(nav);
    }
    private void startContent(LinearLayout top,String title,String subtitle){
        top.addView(text(title,27,DARK,true));gap(top,3);top.addView(text(subtitle,12,MUTED,false));
        ScrollView sc=new ScrollView(this);sc.setFillViewport(false);content=column();pad(content,20,12,20,18);sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    }
    private void renderLists(LinearLayout top){
        int total=data("lists").length(),done=0;JSONArray lists=data("lists");for(int i=0;i<lists.length();i++)if(allDone(lists.optJSONObject(i)))done++;
        startContent(top,"Your lists","Everything you need, in one place.");
        LinearLayout hero=column();hero.setBackground(bg(GREEN,22));pad(hero,18,17,18,17);
        TextView eyebrow=text("YOUR DAY, ORGANIZED",10,0xffd6eadf,true);hero.addView(eyebrow);gap(hero,8);
        LinearLayout stats=row();LinearLayout st1=column();st1.addView(text(""+total,27,WHITE,true));st1.addView(text("Active lists",11,0xffdcece2,false));stats.addView(st1,new LinearLayout.LayoutParams(0,-2,1));LinearLayout st2=column();st2.addView(text(""+done,27,WHITE,true));st2.addView(text("Completed",11,0xffdcece2,false));stats.addView(st2,new LinearLayout.LayoutParams(0,-2,1));hero.addView(stats);
        content.addView(hero);gap(content,16);
        LinearLayout searchRow=row();searchBox=new EditText(this);searchBox.setSingleLine(true);searchBox.setTextSize(14);searchBox.setHint("Search your lists");searchBox.setTextColor(DARK);searchBox.setHintTextColor(MUTED);searchBox.setBackground(bg(WHITE,14));searchBox.setCompoundDrawablePadding(dp(8));pad(searchBox,14,4,14,4);searchBox.setText(search);searchRow.addView(searchBox,new LinearLayout.LayoutParams(0,dp(48),1));content.addView(searchRow);searchBox.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int before,int count){search=s.toString();showListCards();}public void afterTextChanged(android.text.Editable e){}});
        gap(content,16);showListCards();
        if(lists.length()==0){empty("No checklists yet","Create a list or start from a template.");}
    }
    private void showListCards(){
        if(content==null)return;
        // Keep the search control and hero; rebuild only the list area after search.
        int from=3; // hero, gap, search row
        while(content.getChildCount()>from)content.removeViewAt(from);
        JSONArray lists=data("lists");boolean found=false;ArrayList<JSONObject> recent=new ArrayList<>();for(int i=0;i<lists.length();i++){JSONObject x=lists.optJSONObject(i);if(x!=null)recent.add(x);}Collections.sort(recent,(a,b)->Long.compare(b.optLong("lastOpened",0),a.optLong("lastOpened",0)));
        for(JSONObject l:recent){String n=l.optString("name");if(!n.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))continue;found=true;gap(content,8);listCard(l);}
        if(!found&&lists.length()>0){gap(content,10);content.addView(text(search.isEmpty()?"No active lists":"No matching lists",13,MUTED,false));}
        gap(content,14);
        buttonCard(content,"＋  Create a new list","Start with a blank checklist",()->createListDialog(),true);
        buttonCard(content,"Browse templates","Start faster with a ready-made list",()->{tab="Templates";render();},false);
    }
    private void listCard(JSONObject l){
        LinearLayout card=column();card.setBackground(stroke(WHITE,18,LINE));pad(card,15,14,14,14);
        LinearLayout head=row();TextView dot=text("●",13,colorOf(l.optString("color")),true);head.addView(dot);TextView name=text(l.optString("name"),16,DARK,true);pad(name,8,0,0,0);head.addView(name,new LinearLayout.LayoutParams(0,-2,1));TextView more=text("•••",17,MUTED,true);head.addView(more);more.setOnClickListener(v->listOptions(l));card.addView(head);
        JSONArray items=l.optJSONArray("items");int total=items==null?0:items.length(),d=completed(l);gap(card,10);
        LinearLayout info=row();info.addView(text(total+" items",11,MUTED,false),new LinearLayout.LayoutParams(0,-2,1));info.addView(text(d+" of "+total+" done",11,GREEN,true));card.addView(info);gap(card,8);
        ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(Math.max(1,total));pb.setProgress(d);pb.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffe9eee9));card.addView(pb,lp(-1,5));
        long reminder=l.optLong("reminder",0);if(reminder>System.currentTimeMillis()){gap(card,8);card.addView(text("◷  "+new java.text.SimpleDateFormat("EEE, d MMM · h:mm a",Locale.getDefault()).format(new Date(reminder)),11,MUTED,false));}
        card.setOnClickListener(v->detail(l));card.setOnLongClickListener(v->{listOptions(l);return true;});
        LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(2);content.addView(card,p);
    }
    private void renderTemplates(LinearLayout top){
        startContent(top,"Templates","Ready-made lists you can reuse anytime.");
        JSONArray a=data("templates");for(int i=0;i<a.length();i++){JSONObject t=a.optJSONObject(i);if(t!=null)templateCard(t);}
        buttonCard(content,"＋  Create template","Save a reusable checklist",()->createTemplateDialog(),true);
        gap(content,10);buttonCard(content,"Create a blank list","Make a one-off checklist",()->createListDialog(),false);
    }
    private void templateCard(JSONObject t){
        LinearLayout c=column();c.setBackground(stroke(WHITE,18,LINE));pad(c,15,14,15,14);
        LinearLayout r=row();TextView ic=text("▦",19,GREEN,true);r.addView(ic);TextView name=text(t.optString("name"),16,DARK,true);pad(name,10,0,0,0);r.addView(name,new LinearLayout.LayoutParams(0,-2,1));TextView more=text("•••",18,MUTED,true);r.addView(more);more.setOnClickListener(v->templateOptions(t));c.addView(r);
        gap(c,6);JSONArray its=t.optJSONArray("items");c.addView(text((its==null?0:its.length())+" items · reusable template",11,MUTED,false));
        gap(c,12);LinearLayout actions=row();TextView edit=text("✎  Edit template",13,GREEN,true);edit.setGravity(Gravity.CENTER);edit.setBackground(stroke(WHITE,11,LINE));actions.addView(edit,new LinearLayout.LayoutParams(0,dp(40),1));edit.setOnClickListener(v->detail(t));TextView start=text("Start checklist  →",13,WHITE,true);start.setGravity(Gravity.CENTER);start.setBackground(bg(GREEN,11));LinearLayout.LayoutParams sp=lp(0,40);sp.leftMargin=dp(8);sp.weight=1;actions.addView(start,sp);start.setOnClickListener(v->startFromTemplate(t));c.addView(actions);
        c.setOnClickListener(v->detail(t));LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(10);content.addView(c,p);
    }
    private void renderHistory(LinearLayout top){
        startContent(top,"History","A record of checklists you've completed.");
        JSONArray a=data("history");if(a.length()==0){empty("Nothing completed yet","Completed checklists will appear here.");return;}
        for(int i=a.length()-1;i>=0;i--){JSONObject l=a.optJSONObject(i);if(l==null)continue;LinearLayout c=column();c.setBackground(stroke(WHITE,16,LINE));pad(c,15,13,15,13);LinearLayout r=row();TextView tick=text("✓",18,GREEN,true);r.addView(tick);TextView name=text(l.optString("name"),15,DARK,true);pad(name,9,0,0,0);r.addView(name,new LinearLayout.LayoutParams(0,-2,1));TextView menu=text("•••",16,MUTED,true);r.addView(menu);menu.setOnClickListener(v->historyOptions(l));c.addView(r);gap(c,5);c.addView(text(l.optString("completedAt","Completed"),11,MUTED,false));c.setOnClickListener(v->historyOptions(l));LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(9);content.addView(c,p);}
    }
    private void empty(String title,String subtitle){LinearLayout e=column();e.setGravity(Gravity.CENTER);e.setBackground(bg(WHITE,18));pad(e,18,24,18,24);TextView icon=text("✓",27,GREEN,true);icon.setGravity(Gravity.CENTER);e.addView(icon,lp(-1,42));TextView t=text(title,16,DARK,true);t.setGravity(Gravity.CENTER);e.addView(t);TextView s=text(subtitle,12,MUTED,false);s.setGravity(Gravity.CENTER);e.addView(s);LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(12);content.addView(e,p);}
    private void buttonCard(LinearLayout parent,String title,String sub,Runnable action,boolean primary){LinearLayout c=column();c.setBackground(primary?bg(GREEN,16):stroke(WHITE,16,LINE));pad(c,15,13,15,13);c.addView(text(title,15,primary?WHITE:DARK,true));gap(c,3);c.addView(text(sub,11,primary?0xffdcece2:MUTED,false));c.setOnClickListener(v->action.run());LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(8);parent.addView(c,p);}
    private int colorOf(String s){try{return Color.parseColor(s);}catch(Exception e){return 0xffdcece2;}}
    private int completed(JSONObject l){JSONArray a=l.optJSONArray("items");int d=0;if(a!=null)for(int i=0;i<a.length();i++)if(a.optJSONObject(i).optBoolean("done"))d++;return d;}
    private boolean allDone(JSONObject l){JSONArray a=l.optJSONArray("items");return a!=null&&a.length()>0&&completed(l)==a.length();}

    private void detail(JSONObject l){
        openedList=l;try{if(!isTemplate(l)){l.put("lastOpened",System.currentTimeMillis());save();}}catch(Exception ignored){}root=column();root.setBackgroundColor(BG);setContentView(root);
        LinearLayout header=column();pad(header,20,13,20,12);root.addView(header);
        LinearLayout r=row();TextView back=text("‹",31,GREEN,false);r.addView(back,lp(36,40));back.setOnClickListener(v->render());TextView title=text(l.optString("name"),20,DARK,true);r.addView(title,new LinearLayout.LayoutParams(0,-2,1));TextView menu=text("•••",18,MUTED,true);r.addView(menu);menu.setOnClickListener(v->{if(isTemplate(l))templateOptions(l);else listOptions(l);});header.addView(r);
        JSONArray items=l.optJSONArray("items");int total=items.length(),done=completed(l);
        LinearLayout summary=column();summary.setBackground(bg(GREEN,18));pad(summary,16,13,16,13);LinearLayout stats=row();stats.addView(text(done+"/"+total+" completed",14,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));stats.addView(text(total==0?"Add your first item":Math.round(done*100f/Math.max(1,total))+"%",13,0xffdcece2,true));summary.addView(stats);gap(summary,9);ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(Math.max(1,total));pb.setProgress(done);pb.setProgressTintList(android.content.res.ColorStateList.valueOf(WHITE));pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff63977c));summary.addView(pb,lp(-1,5));header.addView(summary);gap(header,9);
        LinearLayout tools=row();TextView add=text("+ Add item",13,GREEN,true);add.setGravity(Gravity.CENTER);add.setBackground(stroke(WHITE,12,LINE));tools.addView(add,new LinearLayout.LayoutParams(0,dp(42),1));add.setOnClickListener(v->itemDialog(l,null));if(isTemplate(l)){TextView start=text("Start checklist  →",13,WHITE,true);start.setGravity(Gravity.CENTER);start.setBackground(bg(GREEN,12));LinearLayout.LayoutParams st=lp(0,42);st.leftMargin=dp(8);st.weight=1;tools.addView(start,st);start.setOnClickListener(v->startFromTemplate(l));}else{TextView reset=text("Reset",13,MUTED,true);reset.setGravity(Gravity.CENTER);reset.setBackground(stroke(WHITE,12,LINE));LinearLayout.LayoutParams rp=lp(75,42);rp.leftMargin=dp(8);tools.addView(reset,rp);reset.setOnClickListener(v->confirm("Reset checklist?","All items will be unchecked.",()->{for(int i=0;i<items.length();i++)try{items.getJSONObject(i).put("done",false);}catch(Exception ignored){}save();detail(l);}));}header.addView(tools);
        ScrollView sc=new ScrollView(this);content=column();pad(content,20,6,20,16);sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        ArrayList<JSONObject> ordered=new ArrayList<>();for(int i=0;i<items.length();i++)ordered.add(items.optJSONObject(i));Collections.sort(ordered,(a,b)->Boolean.compare(a.optBoolean("done"),b.optBoolean("done")));
        boolean hasPending=false,hasDone=false;for(JSONObject it:ordered){if(!it.optBoolean("done")){if(!hasPending){sectionLabel("TO DO");hasPending=true;}}else if(!hasDone){sectionLabel("COMPLETED");hasDone=true;}itemRow(l,it);}
        if(total==0)empty("Your checklist is empty","Add items using the button above.");
        LinearLayout footer=row();footer.setBackgroundColor(WHITE);pad(footer,16,10,16,10);TextView complete=text(isTemplate(l)?"✓  Done editing template":"✓  Complete checklist",14,WHITE,true);complete.setGravity(Gravity.CENTER);complete.setBackground(bg(GREEN,14));footer.addView(complete,new LinearLayout.LayoutParams(0,dp(48),1));complete.setOnClickListener(v->{if(isTemplate(l)){openedList=null;tab="Templates";render();}else if(items.length()==0){toast("Add at least one item first");}else completeList(l);});root.addView(footer);
    }
    private void sectionLabel(String s){TextView t=text(s,10,MUTED,true);pad(t,2,10,2,6);content.addView(t);}
    private void itemRow(JSONObject l,JSONObject it){
        LinearLayout c=row();c.setBackground(stroke(WHITE,14,LINE));pad(c,11,8,10,8);
        CheckBox check=new CheckBox(this);check.setEnabled(!isTemplate(l));check.setButtonTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{GREEN,MUTED}));check.setChecked(it.optBoolean("done"));c.addView(check,lp(36,42));
        LinearLayout labels=column();TextView n=text(it.optString("name"),14,it.optBoolean("done")?MUTED:DARK,!it.optBoolean("done"));if(it.optBoolean("done"))n.setPaintFlags(n.getPaintFlags()|0x10);labels.addView(n);int qty=it.optInt("qty",1);if(qty>1)labels.addView(text("Quantity: "+qty,10,MUTED,false));c.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        TextView more=text("⋮",22,MUTED,true);more.setGravity(Gravity.CENTER);c.addView(more,lp(30,40));more.setOnClickListener(v->itemOptions(l,it));c.setOnLongClickListener(v->{itemOptions(l,it);return true;});
        check.setOnCheckedChangeListener((b,on)->{try{it.put("done",on);save();detail(l);}catch(Exception ignored){}});
        LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(7);content.addView(c,p);
    }
    private boolean isTemplate(JSONObject l){JSONArray a=data("templates");for(int i=0;i<a.length();i++)if(a.optJSONObject(i).optString("id").equals(l.optString("id")))return true;return false;}
    private void createListDialog(){editNameDialog("New checklist","",name->{if(name==null)return;JSONObject l=makeList(name,"#DDEDE3");data("lists").put(l);save();detail(l);});}
    private void createTemplateDialog(){editNameDialog("New template","",name->{if(name==null)return;JSONObject t=makeList(name,"#E6E8F7");data("templates").put(t);save();tab="Templates";render();toast("Template created. Add items from its menu.");});}
    private interface NameCallback{void done(String value);}
    private void editNameDialog(String title,String initial,NameCallback cb){EditText e=new EditText(this);e.setSingleLine(true);e.setText(initial);e.setHint("Give it a name");e.setTextSize(16);new AlertDialog.Builder(this).setTitle(title).setView(e).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{String s=e.getText().toString().trim();if(s.isEmpty()){toast("Please enter a name");return;}cb.done(s);}).show();}
    private void itemDialog(JSONObject l,JSONObject existing){
        LinearLayout box=column();pad(box,4,2,4,0);EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Item name");name.setText(existing==null?"":existing.optString("name"));box.addView(name);
        EditText qty=new EditText(this);qty.setSingleLine(true);qty.setInputType(InputType.TYPE_CLASS_NUMBER);qty.setHint("Quantity (optional, default 1)");qty.setText(existing!=null&&existing.optInt("qty",1)>1?""+existing.optInt("qty"):"");box.addView(qty);
        new AlertDialog.Builder(this).setTitle(existing==null?"Add item":"Edit item").setView(box).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{String n=name.getText().toString().trim();if(n.isEmpty()){toast("Enter an item name");return;}int q=1;try{q=Math.max(1,Integer.parseInt(qty.getText().toString().trim()));}catch(Exception ignored){}if(existing==null)l.optJSONArray("items").put(makeItem(n,q));else try{existing.put("name",n);existing.put("qty",q);}catch(Exception ignored){}save();detail(l);}).show();
    }
    private void itemOptions(JSONObject l,JSONObject it){
        String[] opts={"Edit item","Move up","Move down","Delete item"};new AlertDialog.Builder(this).setTitle(it.optString("name")).setItems(opts,(d,w)->{JSONArray a=l.optJSONArray("items");int ix=indexOf(a,it);if(w==0)itemDialog(l,it);else if(w==1||w==2){int to=ix+(w==1?-1:1);if(ix>=0&&to>=0&&to<a.length()){Object x=a.opt(ix),y=a.opt(to);try{a.put(ix,y);a.put(to,x);}catch(Exception ignored){}save();detail(l);}}else confirm("Delete item?","This item will be removed.",()->{removeAt(a,ix);save();detail(l);});}).show();
    }
    private int indexOf(JSONArray a,JSONObject target){for(int i=0;i<a.length();i++)if(a.optJSONObject(i)==target||a.optJSONObject(i).optString("id").equals(target.optString("id")))return i;return -1;}
    private void removeAt(JSONArray a,int ix){if(ix<0)return;JSONArray n=array();for(int i=0;i<a.length();i++)if(i!=ix)n.put(a.opt(i));try{if(openedList!=null)openedList.put("items",n);}catch(Exception ignored){}}
    private void listOptions(JSONObject l){
        String[] opts={"Edit list name","Set reminder","Duplicate list","Save as template","Delete list"};
        new AlertDialog.Builder(this).setTitle(l.optString("name")).setItems(opts,(d,w)->{if(w==0)editNameDialog("Rename checklist",l.optString("name"),n->{try{l.put("name",n);save();if(openedList!=null)detail(l);else render();}catch(Exception ignored){}});else if(w==1)reminderDialog(l);else if(w==2){JSONObject copy=cloneList(l,false);data("lists").put(copy);save();render();toast("List duplicated");}else if(w==3){JSONObject t=cloneList(l,true);data("templates").put(t);save();toast("Saved as template");}else confirm("Delete checklist?","This cannot be undone.",()->{removeFrom("lists",l);cancelReminder(l);save();render();});}).show();
    }
    private JSONObject cloneList(JSONObject l,boolean template){JSONObject n=makeList(l.optString("name"),l.optString("color","#DDEDE3"));JSONArray src=l.optJSONArray("items");for(int i=0;src!=null&&i<src.length();i++){JSONObject old=src.optJSONObject(i);n.optJSONArray("items").put(makeItem(old.optString("name"),old.optInt("qty",1)));}return n;}
    private void templateOptions(JSONObject t){String[] opts={"Edit template name","Add template item","Delete template"};new AlertDialog.Builder(this).setTitle(t.optString("name")).setItems(opts,(d,w)->{if(w==0)editNameDialog("Rename template",t.optString("name"),n->{try{t.put("name",n);save();render();}catch(Exception ignored){}});else if(w==1)itemDialog(t,null);else confirm("Delete template?","This will not affect lists already created.",()->{removeFrom("templates",t);save();render();});}).show();}
    private void startFromTemplate(JSONObject t){JSONObject l=cloneList(t,false);data("lists").put(l);save();tab="Lists";detail(l);toast("New checklist created");}
    private void historyOptions(JSONObject l){String[] opts={"Start again","Delete from history"};new AlertDialog.Builder(this).setTitle(l.optString("name")).setItems(opts,(d,w)->{if(w==0){JSONObject n=cloneList(l,false);data("lists").put(n);save();tab="Lists";detail(n);}else confirm("Remove history entry?","",()->{removeFrom("history",l);save();render();});}).show();}
    private void removeFrom(String key,JSONObject target){JSONArray old=data(key),n=array();for(int i=0;i<old.length();i++){JSONObject x=old.optJSONObject(i);if(x!=null&&!x.optString("id").equals(target.optString("id")))n.put(x);}try{state.put(key,n);}catch(Exception ignored){}}
    private void confirm(String title,String msg,Runnable yes){new AlertDialog.Builder(this).setTitle(title).setMessage(msg).setNegativeButton("Cancel",null).setPositiveButton("Confirm",(d,w)->yes.run()).show();}
    private void completeList(JSONObject l){
        try{JSONObject hist=cloneList(l,false);JSONArray src=l.optJSONArray("items");JSONArray copied=array();for(int i=0;i<src.length();i++){JSONObject x=src.optJSONObject(i);JSONObject y=makeItem(x.optString("name"),x.optInt("qty",1));y.put("done",x.optBoolean("done"));copied.put(y);}hist.put("items",copied);hist.put("completedAt",new java.text.SimpleDateFormat("d MMM yyyy · h:mm a",Locale.getDefault()).format(new Date()));data("history").put(hist);removeFrom("lists",l);cancelReminder(l);save();tab="History";render();toast("Checklist completed");}catch(Exception ignored){}
    }
    private void reminderDialog(JSONObject l){
        Calendar c=Calendar.getInstance();long existing=l.optLong("reminder",0);if(existing>System.currentTimeMillis())c.setTimeInMillis(existing);
        DatePickerDialog date=new DatePickerDialog(this,(v,y,m,day)->{TimePickerDialog time=new TimePickerDialog(this,(tv,h,min)->{Calendar chosen=Calendar.getInstance();chosen.set(y,m,day,h,min,0);if(chosen.getTimeInMillis()<=System.currentTimeMillis()){toast("Choose a future time");return;}scheduleReminder(l,chosen.getTimeInMillis());},c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),false);time.show();},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH));date.getDatePicker().setMinDate(System.currentTimeMillis());date.setTitle("Choose reminder date");date.show();
    }
    private void scheduleReminder(JSONObject l,long when){
        try{l.put("reminder",when);save();Intent i=new Intent(this,ReminderReceiver.class);i.putExtra("name",l.optString("name"));i.putExtra("id",l.optString("id"));PendingIntent pi=PendingIntent.getBroadcast(this,l.optString("id").hashCode(),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms()){am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);toast("Reminder set (approximate timing)");}else if(Build.VERSION.SDK_INT>=23){am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);toast("Reminder set");}else{am.setExact(AlarmManager.RTC_WAKEUP,when,pi);toast("Reminder set");}if(openedList!=null)detail(l);else render();}catch(Exception e){toast("Could not set reminder");}
    }
    private void cancelReminder(JSONObject l){try{Intent i=new Intent(this,ReminderReceiver.class);i.putExtra("id",l.optString("id"));PendingIntent pi=PendingIntent.getBroadcast(this,l.optString("id").hashCode(),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);((AlarmManager)getSystemService(ALARM_SERVICE)).cancel(pi);l.put("reminder",0);}catch(Exception ignored){}}
    @Override public void onBackPressed(){if(openedList!=null){boolean t=isTemplate(openedList);openedList=null;if(t)tab="Templates";render();}else if(!tab.equals("Lists")){tab="Lists";render();}else super.onBackPressed();}
}