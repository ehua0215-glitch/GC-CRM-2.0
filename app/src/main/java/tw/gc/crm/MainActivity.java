package tw.gc.crm;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.*;
import java.util.*;

public class MainActivity extends Activity {
    static final int GREEN=Color.rgb(4,155,72), NAVY=Color.rgb(2,80,178), BG=Color.rgb(244,247,249), INK=Color.rgb(32,45,58), MUTED=Color.rgb(105,119,132);
    DB db; LinearLayout root, body; EditText search; boolean vipOnly=false;
    public void onCreate(Bundle b){super.onCreate(b); db=new DB(this); showHome();}
    TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(null,Typeface.BOLD); t.setPadding(0,dp(3),0,dp(3)); return t;}
    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void base(String title){ root=col();root.setBackgroundColor(BG);setContentView(root);
        LinearLayout head=col();head.setPadding(dp(20),dp(18),dp(20),dp(18));head.setBackgroundColor(Color.rgb(6,61,50));
        TextView brand=text("GC  /  關鍵生命科技",12,Color.rgb(200,226,213),true);head.addView(brand);
        TextView h=text(title,23,Color.WHITE,true);head.addView(h);root.addView(head);
        body=col();body.setPadding(dp(16),dp(14),dp(16),dp(16));ScrollView sc=new ScrollView(this);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row();nav.setBackgroundColor(Color.WHITE);nav.setPadding(dp(10),dp(10),dp(10),dp(10));
        Button home=navBtn("總覽",()->showHome()), list=navBtn("客戶",()->showList()), add=navBtn("＋ 新增",()->edit(null));
        nav.addView(home,new LinearLayout.LayoutParams(0,dp(48),1));nav.addView(list,new LinearLayout.LayoutParams(0,dp(48),1));nav.addView(add,new LinearLayout.LayoutParams(0,dp(48),1));root.addView(nav);
    }
    Button navBtn(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextColor(GREEN);b.setAllCaps(false);b.setOnClickListener(v->r.run());return b;}
    TextView action(String s,Runnable r){TextView t=text(s,15,NAVY,true);t.setPadding(dp(12),dp(10),dp(12),dp(10));t.setOnClickListener(v->r.run());return t;}
    void showHome(){base("客戶總覽");int total=db.count(false),vip=db.count(true);
        LinearLayout cards=row();cards.addView(stat("客戶總數",total+" 位"),new LinearLayout.LayoutParams(0,-2,1));cards.addView(stat("VIP 客戶",vip+" 位"),new LinearLayout.LayoutParams(0,-2,1));body.addView(cards);
        body.addView(text("快速操作",17,INK,true));body.addView(action("＋ 新增客戶",()->edit(null)));body.addView(action("查看全部客戶  →",()->showList()));
        body.addView(text("最近新增",17,INK,true)); listInto(body,"",false);
    }
    View stat(String label,String value){LinearLayout c=col();c.setBackgroundColor(Color.WHITE);c.setPadding(dp(16),dp(16),dp(16),dp(16));TextView a=text(label,13,MUTED,false),b=text(value,25,GREEN,true);c.addView(a);c.addView(b);return c;}
    void showList(){base("客戶資料");search=new EditText(this);search.setSingleLine(true);search.setHint("搜尋編號、姓名、手機");search.setTextSize(15);search.setPadding(dp(14),dp(10),dp(14),dp(10));search.setBackgroundColor(Color.WHITE);body.addView(search);
        body.addView(action(vipOnly?"顯示全部客戶":"只看 VIP 客戶",()->{vipOnly=!vipOnly;showList();}));
        LinearLayout results=col();body.addView(results);Runnable refresh=()->{results.removeAllViews();listInto(results,search.getText().toString(),vipOnly);};search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}public void afterTextChanged(Editable e){}});refresh.run();
    }
    void listInto(LinearLayout target,String q,boolean onlyVip){Cursor c=db.find(q,onlyVip);if(c.getCount()==0)target.addView(text("尚無客戶資料，請新增客戶。",14,MUTED,false));
        while(c.moveToNext()){int id=c.getInt(0);String code=c.getString(1),name=c.getString(2),phone=c.getString(3);boolean vip=c.getInt(4)==1;
            LinearLayout card=col();card.setBackgroundColor(Color.WHITE);card.setPadding(dp(14),dp(12),dp(14),dp(12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);target.addView(card,lp);
            LinearLayout r=row();r.addView(text(name==null||name.isEmpty()?"未命名客戶":name,17,INK,true),new LinearLayout.LayoutParams(0,-2,1));if(vip)r.addView(text("★ VIP",12,Color.rgb(165,119,25),true));card.addView(r);
            card.addView(text((code==null?"":code)+"   "+(phone==null?"":phone),13,MUTED,false));card.setOnClickListener(v->detail(id));
        }c.close();
    }
    void detail(int id){Cursor c=db.one(id);if(!c.moveToFirst()){c.close();showList();return;}String[] labels={"客戶編號","姓名","手機","其他電話","地址","郵遞區號","群組","關係","備註"};String[] vals=new String[9];for(int i=0;i<9;i++)vals[i]=c.isNull(i+1)?"":c.getString(i+1);boolean vip=c.getInt(10)==1;c.close();
        base("客戶詳細資料");body.addView(text(vals[1],24,INK,true));if(vip)body.addView(text("★ VIP 客戶",13,Color.rgb(165,119,25),true));
        for(int i=0;i<labels.length;i++){body.addView(text(labels[i],12,MUTED,true));body.addView(text(vals[i],16,INK,false));}
        body.addView(action("編輯客戶",()->edit(id)));body.addView(action("刪除客戶",()->new AlertDialog.Builder(this).setMessage("確定刪除此客戶？").setNegativeButton("取消",null).setPositiveButton("刪除",(d,w)->{db.delete(id);showList();}).show()));
    }
    void edit(Integer id){Cursor c=id==null?null:db.one(id);if(c!=null)c.moveToFirst();String[] labels={"客戶編號","姓名","手機","其他電話","地址","郵遞區號","群組","關係","備註"};EditText[] fields=new EditText[9];
        ScrollView sv=new ScrollView(this);LinearLayout form=col();form.setPadding(dp(20),dp(12),dp(20),dp(12));sv.addView(form);
        for(int i=0;i<labels.length;i++){form.addView(text(labels[i],13,MUTED,true));EditText e=new EditText(this);e.setSingleLine(i!=4&&i!=8);e.setTextSize(15);e.setPadding(dp(12),dp(7),dp(12),dp(7));e.setBackgroundColor(BG);if(c!=null&&!c.isNull(i+1))e.setText(c.getString(i+1));if(i==0&&id==null)e.setHint("可留空");fields[i]=e;LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);form.addView(e,p);}
        CheckBox vip=new CheckBox(this);vip.setText("VIP 客戶");if(c!=null)vip.setChecked(c.getInt(10)==1);form.addView(vip);
        if(c!=null)c.close();
        new AlertDialog.Builder(this).setTitle(id==null?"新增客戶":"編輯客戶").setView(sv).setNegativeButton("取消",null).setPositiveButton("儲存",(d,w)->{String[] v=new String[9];for(int i=0;i<9;i++)v[i]=fields[i].getText().toString().trim();if(v[1].isEmpty()){Toast.makeText(this,"請填寫客戶姓名",Toast.LENGTH_SHORT).show();return;}db.save(id,v,vip.isChecked());Toast.makeText(this,"客戶資料已儲存",Toast.LENGTH_SHORT).show();showList();}).show();
    }
    static class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"gc_crm.db",null,1);}public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE customers (_id INTEGER PRIMARY KEY AUTOINCREMENT, code TEXT, name TEXT NOT NULL, phone TEXT, other_phone TEXT, address TEXT, postal TEXT, groups TEXT, relation TEXT, notes TEXT, vip INTEGER DEFAULT 0, created_at INTEGER)");}
        public void onUpgrade(SQLiteDatabase d,int o,int n){}
        int count(boolean v){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM customers"+(v?" WHERE vip=1":""),null);c.moveToFirst();int x=c.getInt(0);c.close();return x;}
        Cursor find(String q,boolean v){String like="%"+q+"%";return getReadableDatabase().rawQuery("SELECT _id,code,name,phone,vip FROM customers WHERE (code LIKE ? OR name LIKE ? OR phone LIKE ?)"+(v?" AND vip=1":"")+" ORDER BY _id DESC",new String[]{like,like,like});}
        Cursor one(int id){return getReadableDatabase().rawQuery("SELECT _id,code,name,phone,other_phone,address,postal,groups,relation,notes,vip FROM customers WHERE _id=?",new String[]{""+id});}
        void save(Integer id,String[] v,boolean vip){ContentValues x=new ContentValues();String[] cols={"code","name","phone","other_phone","address","postal","groups","relation","notes"};for(int i=0;i<9;i++)x.put(cols[i],v[i]);x.put("vip",vip?1:0);if(id==null){x.put("created_at",System.currentTimeMillis());getWritableDatabase().insert("customers",null,x);}else getWritableDatabase().update("customers",x,"_id=?",new String[]{""+id});}
        void delete(int id){getWritableDatabase().delete("customers","_id=?",new String[]{""+id});}
    }
}
