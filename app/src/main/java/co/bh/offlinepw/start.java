package co.bh.offlinepw;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.Layout;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.URLSpan;
import android.text.util.Linkify;
import android.util.Base64;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.bouncycastle.crypto.digests.SHA1Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.encoders.Base32;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class start extends AppCompatActivity{

	public db DB=null;
	public Handler H=null;
	public ViewGroup root;
	public ClipboardManager clipboard=null;
	public boolean prevent_back=false;
	public String joke="hala-bia-inja_bia-inja__Bia-inja_Oonja-na";

	// تم و زبان برنامه: پیش‌فرض سیاه و انگلیسی
	public SharedPreferences prefs=null;
	public boolean dark_theme=true;
	public boolean fa_lang=false;
	public int C_BG,C_SURFACE,C_BORDER,C_ACCENT,C_ON_ACCENT,C_TILE,C_TEXT,C_MUTED,C_HINT;

	public boolean isFa(){ return fa_lang; }
	public String t(String en,String fa){ return fa_lang?fa:en; }

	public void loadPrefs(){
		prefs=getSharedPreferences("settings",MODE_PRIVATE);
		dark_theme=prefs.getBoolean("dark",true);
		fa_lang=prefs.getBoolean("fa",false);
		applyColors();
	}

	public void applyColors(){
		if(dark_theme){
			C_BG=0xFF000000; C_SURFACE=0xFF0D0D0D; C_BORDER=0xFF262626;
			C_ACCENT=0xFFFFFFFF; C_ON_ACCENT=0xFF000000; C_TILE=0xFF1A1A1A;
			C_TEXT=0xFFFAFAFA; C_MUTED=0xFF8A8A8A; C_HINT=0xFF666666;
		}else{
			C_BG=0xFFF4F5F7; C_SURFACE=0xFFFFFFFF; C_BORDER=0xFFE3E6EB;
			C_ACCENT=0xFF0B5FFF; C_ON_ACCENT=0xFFFFFFFF; C_TILE=0xFFE8F0FF;
			C_TEXT=0xFF14181F; C_MUTED=0xFF6B7280; C_HINT=0xFF9AA3AF;
		}
	}

	public int dp(float v){
		return (int)(v*getResources().getDisplayMetrics().density+0.5f);
	}

	public GradientDrawable rounded(int fill,int stroke,float radiusDp){
		GradientDrawable g=new GradientDrawable();
		g.setShape(GradientDrawable.RECTANGLE);
		g.setColor(fill);
		g.setCornerRadius(dp(radiusDp));
		if(stroke!=0) g.setStroke(Math.max(1,dp(1)),stroke);
		return g;
	}

	public void styleInput(AppCompatEditText et){
		et.setTextColor(C_TEXT);
		et.setHintTextColor(C_HINT);
		et.setTextSize(15);
		et.setPadding(dp(16),dp(14),dp(16),dp(14));
		ViewCompat.setBackground(et,rounded(C_SURFACE,C_BORDER,12));
		LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
		lp.setMargins(0,0,0,dp(12));
		et.setLayoutParams(lp);
	}

	public AppCompatButton primaryBtn(String text){
		AppCompatButton b=new AppCompatButton(this);
		b.setText(text);
		b.setTextColor(C_ON_ACCENT);
		b.setTextSize(15);
		b.setTypeface(Typeface.DEFAULT_BOLD);
		b.setAllCaps(false);
		b.setPadding(dp(16),dp(13),dp(16),dp(13));
		ViewCompat.setBackground(b,rounded(C_ACCENT,0,12));
		LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
		lp.setMargins(0,dp(2),0,0);
		b.setLayoutParams(lp);
		return b;
	}

	public AppCompatButton ghostBtn(String text){
		AppCompatButton b=new AppCompatButton(this);
		b.setText(text);
		b.setTextColor(C_MUTED);
		b.setTextSize(14);
		b.setAllCaps(false);
		b.setPadding(dp(16),dp(11),dp(16),dp(11));
		ViewCompat.setBackground(b,rounded(Color.TRANSPARENT,0,12));
		b.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
		return b;
	}

	public AppCompatTextView label(String text){
		AppCompatTextView t=new AppCompatTextView(this);
		t.setText(text);
		t.setTextColor(C_MUTED);
		t.setTextSize(12);
		t.setTypeface(Typeface.DEFAULT_BOLD);
		LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
		lp.setMargins(dp(2),dp(10),dp(2),dp(7));
		t.setLayoutParams(lp);
		return t;
	}

	public ConstraintLayout overlay(){
		ConstraintLayout ol=new ConstraintLayout(this);
		ol.setId(ViewCompat.generateViewId());
		ol.setLayoutParams(new ConstraintLayout.LayoutParams(-1,-1));
		ol.setPadding(dp(18),dp(18),dp(18),dp(18));
		ol.setBackgroundColor(C_BG);
		ol.setClickable(true);
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
			ol.setLayoutDirection(fa_lang?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
		return ol;
	}

	public void setupHeader(){
		View root_layout=findViewById(R.id.root_layout);
		if(root_layout!=null){
			root_layout.setBackgroundColor(C_BG);
			if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
				root_layout.setLayoutDirection(fa_lang?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
		}
		AppCompatTextView h_title=findViewById(R.id.header_title);
		if(h_title!=null){ h_title.setText("OfflinePW"); h_title.setTextColor(C_TEXT); }
		AppCompatTextView h_sub=findViewById(R.id.header_sub);
		if(h_sub!=null){ h_sub.setText(t("Password vault","گاوصندوق رمزهای عبور")); h_sub.setTextColor(C_MUTED); }
		AppCompatImageView logo=findViewById(R.id.logo);
		if(logo!=null){
			logo.setColorFilter(C_ON_ACCENT,PorterDuff.Mode.SRC_IN);
			ViewCompat.setBackground(logo,rounded(C_ACCENT,0,12));
		}
		AppCompatButton btn_settings=findViewById(R.id.btn_settings);
		if(btn_settings!=null){
			btn_settings.setTextColor(C_MUTED);
			ViewCompat.setBackground(btn_settings,rounded(C_SURFACE,C_BORDER,12));
			btn_settings.setOnClickListener(v->openSettings());
		}
		Button btn_add=findViewById(R.id.btn_add);
		if(btn_add!=null){
			btn_add.setTextColor(C_ON_ACCENT);
			ViewCompat.setBackground(btn_add,rounded(C_ACCENT,0,16));
		}
	}

	public AppCompatButton optionBtn(String text,boolean selected){
		AppCompatButton b=new AppCompatButton(this);
		b.setText(text);
		b.setAllCaps(false);
		b.setTextSize(14);
		b.setTypeface(selected?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
		b.setTextColor(selected?C_ON_ACCENT:C_TEXT);
		b.setPadding(dp(14),dp(11),dp(14),dp(11));
		ViewCompat.setBackground(b,rounded(selected?C_ACCENT:C_SURFACE,C_BORDER,12));
		LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1f);
		lp.setMargins(dp(4),0,dp(4),0);
		b.setLayoutParams(lp);
		return b;
	}

	public void openSettings(){
		ConstraintLayout ol=overlay();
		ol.setBackgroundColor(C_BG);
		LinearLayout sheet=new LinearLayout(this);
		sheet.setId(ViewCompat.generateViewId());
		sheet.setOrientation(LinearLayout.VERTICAL);
		sheet.setPadding(dp(20),dp(20),dp(20),dp(14));
		sheet.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
		ViewCompat.setBackground(sheet,rounded(C_SURFACE,C_BORDER,18));

		AppCompatTextView title=new AppCompatTextView(this);
		title.setText(t("Settings","تنظیمات"));
		title.setTextColor(C_TEXT);
		title.setTextSize(17);
		title.setTypeface(Typeface.DEFAULT_BOLD);
		sheet.addView(title);

		sheet.addView(label(t("Theme","تم برنامه")));
		LinearLayout theme_row=new LinearLayout(this);
		theme_row.setOrientation(LinearLayout.HORIZONTAL);
		AppCompatButton btn_black=optionBtn(t("Black","سیاه"),dark_theme);
		AppCompatButton btn_white=optionBtn(t("White","سفید"),!dark_theme);
		btn_black.setOnClickListener(v->{ prefs.edit().putBoolean("dark",true).apply(); dark_theme=true; applyColors(); root.removeView(ol); setupHeader(); re_draw(); openSettings(); });
		btn_white.setOnClickListener(v->{ prefs.edit().putBoolean("dark",false).apply(); dark_theme=false; applyColors(); root.removeView(ol); setupHeader(); re_draw(); openSettings(); });
		theme_row.addView(btn_black);
		theme_row.addView(btn_white);
		sheet.addView(theme_row);

		sheet.addView(label(t("Language","زبان برنامه")));
		LinearLayout lang_row=new LinearLayout(this);
		lang_row.setOrientation(LinearLayout.HORIZONTAL);
		AppCompatButton btn_en=optionBtn("English",!fa_lang);
		AppCompatButton btn_fa=optionBtn("فارسی",fa_lang);
		btn_en.setOnClickListener(v->{ prefs.edit().putBoolean("fa",false).apply(); fa_lang=false; root.removeView(ol); setupHeader(); re_draw(); openSettings(); });
		btn_fa.setOnClickListener(v->{ prefs.edit().putBoolean("fa",true).apply(); fa_lang=true; root.removeView(ol); setupHeader(); re_draw(); openSettings(); });
		lang_row.addView(btn_en);
		lang_row.addView(btn_fa);
		sheet.addView(lang_row);

		AppCompatButton btn_close=ghostBtn(t("Close","بستن"));
		LinearLayout.LayoutParams cl_lp=new LinearLayout.LayoutParams(-1,-2);
		cl_lp.setMargins(0,dp(14),0,0);
		btn_close.setLayoutParams(cl_lp);
		btn_close.setOnClickListener(v->{ prevent_back=false; root.removeView(ol); });
		sheet.addView(btn_close);

		ol.addView(sheet);
		center_it(ol,sheet);
		root.addView(ol);
		prevent_back=true;
	}

	@Override protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.start);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);
		loadPrefs();
		setupHeader();
		root=findViewById(android.R.id.content);

		getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true){
			@Override public void handleOnBackPressed(){
				String curr=KV("path");
				if(prevent_back) return;
				if(curr.equals("0")){
					alert(t("Exit the app?","از برنامه خارج شوی؟"),(di,i)->{if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();},(di,i)->{});
				}else{
					KV("path",DB.se1("select parent from cat where id="+curr+";"));
					re_draw();
				}
			}
		});

		DB=new db(this);
		if(!DB.mem.containsKey("ok"))
			toast(t("Error: memory not loaded","خطا: حافظه بارگذاری نشد"));
		if(KV("ready").isEmpty()){
			Cursor keys=DB.sel("select * from kv;");
			if(keys!=null&&keys.getCount()>0){
				DB.mem.put("ready","9");
				keys.moveToFirst();
				do{
					String k="", v="";
					try{
						k=keys.getString(0);
						v=keys.getString(1);
					}catch(Exception ignored){
						KV("ready","6");
					}
					if(!k.isEmpty())
						KV(k,v);
				}while(keys.moveToNext());
				keys.close();
			}else KV("ready","4");
		}else toast(t("Database error","خطا در دیتابیس"));
		if(toInt(KV("ready"))<10)
			toast(t("Error while loading","خطا هنگام بارگذاری"));

		Button btn_add=findViewById(R.id.btn_add);
		KV("path","0");
		String mjoke=KV("m_joke");

		H=new Handler(Looper.getMainLooper());

		// صفحهٔ باز کردن گاوصندوق
		ConstraintLayout ol_first=overlay();
		LinearLayout unlock_ll=new LinearLayout(this);
		unlock_ll.setId(ViewCompat.generateViewId());
		unlock_ll.setOrientation(LinearLayout.VERTICAL);
		unlock_ll.setGravity(Gravity.CENTER_HORIZONTAL);
		unlock_ll.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));

		LinearLayout shield_box=new LinearLayout(this);
		shield_box.setGravity(Gravity.CENTER);
		LinearLayout.LayoutParams sb_lp=new LinearLayout.LayoutParams(dp(74),dp(74));
		sb_lp.setMargins(0,0,0,dp(20));
		shield_box.setLayoutParams(sb_lp);
		ViewCompat.setBackground(shield_box,rounded(C_SURFACE,C_BORDER,20));
		AppCompatImageView shield=new AppCompatImageView(this);
		shield.setLayoutParams(new ViewGroup.LayoutParams(dp(36),dp(36)));
		shield.setImageResource(R.drawable.shield);
		shield.setColorFilter(C_TEXT,PorterDuff.Mode.SRC_IN);
		shield_box.addView(shield);
		unlock_ll.addView(shield_box);

		AppCompatTextView unlock_title=new AppCompatTextView(this);
		unlock_title.setText(mjoke.isEmpty()?t("Create your vault","ساختن گاوصندوق"):t("Vault is locked","گاوصندوق قفل است"));
		unlock_title.setTextColor(C_TEXT);
		unlock_title.setTextSize(22);
		unlock_title.setTypeface(Typeface.DEFAULT_BOLD);
		unlock_title.setGravity(Gravity.CENTER);
		unlock_ll.addView(unlock_title);

		AppCompatTextView unlock_sub=new AppCompatTextView(this);
		unlock_sub.setText(mjoke.isEmpty()?t("Choose a long master password","یک رمز اصلی طولانی انتخاب کن"):t("Enter your master password","رمز اصلی را وارد کن"));
		unlock_sub.setTextColor(C_MUTED);
		unlock_sub.setTextSize(13);
		unlock_sub.setGravity(Gravity.CENTER);
		LinearLayout.LayoutParams us_lp=new LinearLayout.LayoutParams(-1,-2);
		us_lp.setMargins(0,dp(8),0,dp(30));
		unlock_sub.setLayoutParams(us_lp);
		unlock_ll.addView(unlock_sub);

		AppCompatEditText inp_mkey1=new AppCompatEditText(this);
		inp_mkey1.setSingleLine(true);
		inp_mkey1.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
		inp_mkey1.setLongClickable(false);
		inp_mkey1.setGravity(Gravity.CENTER);
		inp_mkey1.setCustomSelectionActionModeCallback(new ActionMode.Callback(){
			public boolean onCreateActionMode(ActionMode mode, Menu menu){return false;}
			public boolean onPrepareActionMode(ActionMode mode, Menu menu){return false;}
			public boolean onActionItemClicked(ActionMode mode, MenuItem item){return false;}
			public void onDestroyActionMode(ActionMode mode){}
		});
		inp_mkey1.setHint(t("Master password","رمز اصلی"));
		styleInput(inp_mkey1);
		unlock_ll.addView(inp_mkey1);

		AppCompatEditText inp_mkey2=new AppCompatEditText(this);
		inp_mkey2.setSingleLine(true);
		inp_mkey2.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
		inp_mkey2.setLongClickable(false);
		inp_mkey2.setTextIsSelectable(false);
		inp_mkey2.setGravity(Gravity.CENTER);
		inp_mkey2.setHint(t("Repeat master password","تکرار رمز اصلی"));
		styleInput(inp_mkey2);
		if(mjoke.isEmpty())
			unlock_ll.addView(inp_mkey2);

		AppCompatButton btn_ok=primaryBtn(mjoke.isEmpty()?t("Create vault","ساختن گاوصندوق"):t("Unlock","باز کردن"));
		unlock_ll.addView(btn_ok);
		AppCompatButton btn_cancel=ghostBtn(t("Cancel","انصراف"));
		btn_cancel.setOnClickListener(v1->{if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();});
		unlock_ll.addView(btn_cancel);

		ol_first.addView(unlock_ll);
		center_it(ol_first,unlock_ll);
		root.addView(ol_first);
		inp_mkey1.requestFocus();
		prevent_back=true;

		if(mjoke.isEmpty()){
			btn_add.setVisibility(View.GONE);
			btn_ok.setOnClickListener(v1->{
				String mkey1_str=toStr(inp_mkey1.getText());
				String mkey2_str=toStr(inp_mkey2.getText());
				if(mkey1_str.equals(mkey2_str)){
					if(mkey1_str.length()>29){
						byte[] salt=new byte[16];
						byte[] iv=new byte[16];
						SecureRandom rnd=new SecureRandom();
						rnd.nextBytes(salt);
						String salt_str=Base64.encodeToString(salt,Base64.NO_WRAP);
						KV("m_salt",salt_str);
						DB.ins("kv",new String[]{"k","m_salt","v",salt_str});
						rnd.nextBytes(iv);
						String iv_str=Base64.encodeToString(iv,Base64.NO_WRAP);
						KV("m_iv",iv_str);
						DB.ins("kv",new String[]{"k","m_iv","v",iv_str});
						byte[] key=crypt.deriveKey(mkey1_str,salt);
						String Enc=crypt.enc(joke,key,iv);
						KV("m_joke",Enc);
						if(!Enc.isEmpty() && DB.ins("kv",new String[]{"k","m_joke","v",Enc})>-1){
							KV("m_key",mkey1_str);
							btn_add.setVisibility(View.VISIBLE);
							root.removeView(ol_first);
							prevent_back=false;
							re_draw();
							alert(t("Now you can create folders and save your passwords in them","حالا می‌توانی پوشه بسازی و رمزهایت را داخلشان بنویسی"));
						}
					}else alert(t("Master password must be more than 30 characters","رمز اصلی باید بیشتر از ۳۰ حرف باشد"));
				}else alert(t("The two passwords do not match","دو رمز با هم یکی نیستند"));
			});
			alert(t("Your master password is not stored in the app; if you forget it, recovery is impossible!","رمز اصلی تو در برنامه ذخیره نمی‌شود؛ اگر فراموشش کنی، بازیابی ممکن نیست!"));
		}else{
			String msalt=KV("m_salt");
			String miv=KV("m_iv");
			btn_ok.setOnClickListener(v1->{
				String login_str=toStr(inp_mkey1.getText());
				if(login_str.length()>29){
					byte[] salt=Base64.decode(msalt,Base64.DEFAULT);
					byte[] iv=Base64.decode(miv,Base64.DEFAULT);
					String Dec=crypt.dec(mjoke,crypt.deriveKey(login_str,salt),iv);
					if(Dec.equals(joke)){
						KV("m_key",login_str);
						root.removeView(ol_first);
						prevent_back=false;
						re_draw();
					}else alert(t("Master password is incorrect","رمز اصلی اشتباه است"),(di,i)->{if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();},null);
				}else alert(t("Master password must be more than 30 characters","رمز اصلی باید بیشتر از ۳۰ حرف باشد"));
			});
			re_draw();
		}

		btn_add.setOnClickListener(v1->{
			ConstraintLayout ol_isset=overlay();
			ol_isset.setBackgroundColor(C_BG);

			LinearLayout sheet=new LinearLayout(this);
			sheet.setId(ViewCompat.generateViewId());
			sheet.setOrientation(LinearLayout.VERTICAL);
			sheet.setPadding(dp(20),dp(20),dp(20),dp(14));
			sheet.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
			ViewCompat.setBackground(sheet,rounded(C_SURFACE,C_BORDER,18));

			AppCompatTextView sheet_title=new AppCompatTextView(this);
			sheet_title.setText(t("Create","ساختن"));
			sheet_title.setTextColor(C_TEXT);
			sheet_title.setTextSize(17);
			sheet_title.setTypeface(Typeface.DEFAULT_BOLD);
			LinearLayout.LayoutParams st_lp=new LinearLayout.LayoutParams(-1,-2);
			st_lp.setMargins(0,0,0,dp(14));
			sheet_title.setLayoutParams(st_lp);
			sheet.addView(sheet_title);

			AppCompatEditText inp_name=new AppCompatEditText(this);
			inp_name.setSingleLine(true);
			inp_name.setVisibility(View.GONE);
			styleInput(inp_name);
			sheet.addView(inp_name);

			AppCompatButton btn_folder=primaryBtn(t("New folder","پوشهٔ تازه"));
			AppCompatButton btn_card=primaryBtn(t("New card","کارت تازه"));
			LinearLayout.LayoutParams bc_lp=new LinearLayout.LayoutParams(-1,-2);
			bc_lp.setMargins(0,dp(10),0,0);
			btn_card.setLayoutParams(bc_lp);
			ViewCompat.setBackground(btn_card,rounded(C_TILE,C_BORDER,12));
			sheet.addView(btn_folder);
			sheet.addView(btn_card);

			AppCompatButton btn_save=primaryBtn(t("Create","ساختن"));
			btn_save.setVisibility(View.GONE);
			sheet.addView(btn_save);
			AppCompatButton btn_close=ghostBtn(t("Cancel","انصراف"));
			sheet.addView(btn_close);

			final boolean[] is_folder={true};
			btn_folder.setOnClickListener(v2->{
				is_folder[0]=true;
				inp_name.setHint(t("Folder name","نام پوشه"));
				inp_name.setVisibility(View.VISIBLE);
				btn_folder.setVisibility(View.GONE);
				btn_card.setVisibility(View.GONE);
				btn_save.setVisibility(View.VISIBLE);
				inp_name.requestFocus();
			});
			btn_card.setOnClickListener(v2->{
				is_folder[0]=false;
				inp_name.setHint(t("Card name","نام کارت"));
				inp_name.setVisibility(View.VISIBLE);
				btn_folder.setVisibility(View.GONE);
				btn_card.setVisibility(View.GONE);
				btn_save.setVisibility(View.VISIBLE);
				inp_name.requestFocus();
			});
			btn_save.setOnClickListener(v2->{
				String name=inp_name.getText().toString();
				if(name.length()>2){
					String curr=KV("path");
					if(is_folder[0]){
						int exists=toInt(DB.se1("select 1 from cat where parent="+curr+" and title='"+safe_sql(name)+"';"));
						if(exists==0){
							if(DB.ins("cat",new String[]{"parent",curr,"title",name})>-1){
								prevent_back=false;
								root.removeView(ol_isset);
								re_draw();
							}
						}else alert(t("Such a folder already exists!","چنین پوشه‌ای هست!"));
					}else{
						int exists=toInt(DB.se1("select 1 from pw where cat="+curr+" and title='"+safe_sql(name)+"';"));
						if(exists==0){
							if(DB.ins("pw",new String[]{"cat",curr,"title",name,"user","","pw","","totp","","hint",""})>-1){
								prevent_back=false;
								root.removeView(ol_isset);
								re_draw();
							}else alert(t("First create a folder, then create a card inside it","اول یک پوشه بساز، بعد داخلش کارت بساز"),(di,i)->{root.removeView(ol_isset);},null);
						}else alert(t("Such a card already exists!","چنین کارتی هست!"));
					}
				}else{
					ViewCompat.setBackground(inp_name,rounded(C_SURFACE,0xFFDC2626,12));
				}
			});
			btn_close.setOnClickListener(v2->{
				prevent_back=false;
				root.removeView(ol_isset);
			});

			ol_isset.addView(sheet);
			center_it(ol_isset,sheet);
			root.addView(ol_isset);
			prevent_back=true;
		});

		ActivityResultLauncher<String[]> picker;
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.KITKAT){
			picker=registerForActivityResult(
				new ActivityResultContracts.OpenDocument(),uri->{
					if(uri==null){ toast(t("Cancelled","لغو شد"));return; }
					try(InputStream in=getContentResolver().openInputStream(uri)){
						File db=getDatabasePath("db1.db");
						SQLiteDatabase.deleteDatabase(db);
						try(OutputStream out=new FileOutputStream(db)){
							int n;byte[] buf=new byte[8192];
							while((n=in.read(buf))>0) out.write(buf,0,n);
						}
						alert(t("Database restored successfully","دیتابیس با موفقیت برگردانده شد"),(di,i)->{
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();
						});
					}catch(IOException e){ toast(t("Restore failed","برگرداندن ناموفق بود")); }
				}
			);
		}else picker=null;
		btn_add.setOnLongClickListener(v1->{
			DB.db1.close();
			DB.close();
			new MaterialAlertDialogBuilder(start.this){{
				setCancelable(false);
				setIcon(android.R.drawable.ic_dialog_info);
				setTitle(t("Back up the whole database?","از کل دیتابیس پشتیبان می‌گیری؟"));
				setNegativeButton(t("Backup","پشتیبان‌گیری"),(di,i)->{
					boolean ok=true;
					try{
						File db=getContext().getDatabasePath("db1.db");
						File exportDir=new File(getContext().getFilesDir(),"exports");
						if(!exportDir.exists()) exportDir.mkdirs();
						String fn=new SimpleDateFormat("yyMMdd_HHmmss",Locale.getDefault()).format(new Date()) + ".db";
						File exportFile=new File(exportDir,fn);
						try(FileChannel src=new FileInputStream(db).getChannel();
							FileChannel dst=new FileOutputStream(exportFile).getChannel() ){
							dst.transferFrom(src,0,src.size());
						}
						Uri cUri=FileProvider.getUriForFile(getContext(),getContext().getPackageName()+".fileprovider",exportFile);
						Intent shareIntent=new Intent(Intent.ACTION_SEND);
						shareIntent.setType("application/octet-stream");
						shareIntent.putExtra(Intent.EXTRA_STREAM,cUri);
						shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
						getContext().startActivity(Intent.createChooser(shareIntent,t("Export","صادر کردن")));
					}catch(Exception e){ok=false;}
					if(ok){
						alert(t("Database file saved successfully","فایل دیتابیس با موفقیت ذخیره شد"),(di2,i2)->{
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();
						});
					}
				});
				if(picker!=null)
					setPositiveButton(t("Restore","برگرداندن"),(di,i)-> picker.launch(new String[]{"*/*"}) );
			}}.show();
			return false;
		});
	}

	public Drawable selectableItemBg(Context cx){
		TypedValue outValue=new TypedValue();
		cx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground,outValue,true);
		return ContextCompat.getDrawable(cx,outValue.resourceId);
	}

	public int toInt(Object o){
		if(o instanceof Integer) return (int)o;
		if(o==null) return 0;
		if(o instanceof Boolean) return Boolean.TRUE.equals(o)?1:0;
		String str=toStr(o);
		if(str.isEmpty()) return 0;
		try{
			Matcher m=Pattern.compile("\\-?(?!0)\\d{1,9}").matcher(str);
			if(m.find()){
				str=toStr(m.group(0));
			}else return 0;
		}catch(Exception e){
			return 0;
		}
		int out=0;
		try{
			out=Integer.parseInt(str);
		}catch(Exception ignored){}
		return out;
	}

	public String toStr(Object o){
		if(o instanceof String) return (String)o;
		if(o==null) return "";
		if(o instanceof Boolean) return Boolean.TRUE.equals(o)?"true":"false";
		if(o instanceof Integer||o instanceof Long) return String.valueOf(o);
		try{
			return o.toString();
		}catch(Exception ignored){}
		return "";
	}

	public String KV(String key){
		if(!key.isEmpty()&&DB!=null&&DB.mem.containsKey("ok")&&toInt(DB.mem.get("ready"))>9&&DB.mem.containsKey(key))
			return toStr(DB.mem.get(key));
		return "";
	}

	public boolean KV(String key,String val){
		if(!key.isEmpty()&&DB!=null&&DB.mem.containsKey("ok")&&toInt(DB.mem.get("ready"))>0){
			DB.mem.put(key,val);
			return true;
		}
		return false;
	}

	public String safe_sql(String str){
		return str.replaceAll("[\\x00-\\x1F\\x7F-\\x9F\\x22\\x27]","");
	}
	public void toast(String txt){
		Toast.makeText(this,txt,Toast.LENGTH_LONG).show();
	}
	public void copy_to_clipboard(String str,String toast_str){
		if(clipboard==null)
			clipboard=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
		if(clipboard!=null){
			ClipData clip=ClipData.newPlainText("text",str);
			if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.N){
				PersistableBundle extras=new PersistableBundle();
				extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE,true);
				clip.getDescription().setExtras(extras);
			}
			clipboard.setPrimaryClip(clip);
			if(!toast_str.isEmpty())
				Toast.makeText(start.this,toast_str,Toast.LENGTH_SHORT).show();
		}
	}

	public void alert(String txt){ alert(txt,null,null); }
	public void alert(String txt,DialogInterface.OnClickListener ok){
		new MaterialAlertDialogBuilder(start.this){{
			setCancelable(false);
			setIcon(android.R.drawable.ic_dialog_alert);
			setMessage(txt);
			setPositiveButton(t("OK","باشه"),ok);
		}}.show();
	}
	public void alert(String txt,DialogInterface.OnClickListener ok,DialogInterface.OnClickListener cl){
		MaterialAlertDialogBuilder ad=new MaterialAlertDialogBuilder(start.this){{
			setCancelable(false);
			setIcon(android.R.drawable.ic_dialog_alert);
			setMessage(txt);
			if(cl!=null)
				setNegativeButton(t("Cancel","انصراف"),cl);
			setPositiveButton(t("OK","باشه"),ok);
		}};
		ad.show();
	}

	public LinearLayout entryRow(int iconRes,String title,String subtitle){
		LinearLayout row=new LinearLayout(this);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setPadding(dp(14),dp(13),dp(14),dp(13));
		LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
		lp.setMargins(0,0,0,dp(9));
		row.setLayoutParams(lp);
		ViewCompat.setBackground(row,rounded(C_SURFACE,C_BORDER,14));
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
			row.setLayoutDirection(fa_lang?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);

		LinearLayout tile=new LinearLayout(this);
		tile.setGravity(Gravity.CENTER);
		tile.setLayoutParams(new LinearLayout.LayoutParams(dp(42),dp(42)));
		ViewCompat.setBackground(tile,rounded(C_TILE,0,11));
		AppCompatImageView icon=new AppCompatImageView(this);
		icon.setLayoutParams(new ViewGroup.LayoutParams(dp(24),dp(24)));
		icon.setImageResource(iconRes);
		icon.setColorFilter(dark_theme?C_TEXT:C_ACCENT,PorterDuff.Mode.SRC_IN);
		tile.addView(icon);
		row.addView(tile);

		LinearLayout texts=new LinearLayout(this);
		texts.setOrientation(LinearLayout.VERTICAL);
		LinearLayout.LayoutParams t_lp=new LinearLayout.LayoutParams(0,-2,1f);
		t_lp.setMargins(dp(12),0,dp(12),0);
		texts.setLayoutParams(t_lp);
		AppCompatTextView text=new AppCompatTextView(this);
		text.setTextSize(15);
		text.setTextColor(C_TEXT);
		text.setTypeface(Typeface.DEFAULT_BOLD);
		text.setSingleLine(true);
		text.setText(title);
		texts.addView(text);
		AppCompatTextView sub=new AppCompatTextView(this);
		sub.setTextSize(11.5f);
		sub.setTextColor(C_MUTED);
		sub.setText(subtitle);
		texts.addView(sub);
		row.addView(texts);
		return row;
	}

	public void re_draw(){
		String curr=KV("path");
		ArrayList<HashMap<String,String>> folders=DB.selrow("select id,title from cat where parent="+curr+";");
		ScrollView sv2=findViewById(R.id.sv2);
		sv2.removeAllViews();
		LinearLayout cl1=new LinearLayout(start.this);
		cl1.setOrientation(LinearLayout.VERTICAL);
		cl1.setPadding(dp(18),dp(6),dp(18),0);
		boolean have_any_record=false;

		if(!folders.isEmpty()){
			have_any_record=true;
			for(HashMap<String,String> row:folders){
				LinearLayout entry=entryRow(R.drawable.folder,toStr(row.get("title")),t("Folder","پوشه"));
				entry.setOnClickListener(v1->{
					KV("path",row.get("id"));
					re_draw();
				});
				entry.setOnLongClickListener(v1->{
					alert(
						t("Delete this folder and everything inside it?","این پوشه و همهٔ زیرمجموعه‌اش حذف شود؟"),
						(di,i)->{
							DB.exe("delete from cat where id="+toInt(row.get("id"))+";");
							re_draw();
						},
						(di,i)->{}
					);
					return false;
				});
				cl1.addView(entry);
			}
		}

		ArrayList<HashMap<String,String>> cards=DB.selrow("select rowid,title,user,pw,totp,hint from pw where cat="+curr+";");
		if(!cards.isEmpty()){
			have_any_record=true;
			for(HashMap<String,String> row:cards){
				LinearLayout entry=entryRow(R.drawable.card,toStr(row.get("title")),t("Password card","کارت رمز"));
				entry.setOnClickListener(v1->openCard(row));
				entry.setOnLongClickListener(v1->{
					alert(
						t("Delete this card?","این کارت حذف شود؟"),
						(di,i)->{
							DB.exe("delete from pw where rowid="+toInt(row.get("rowid"))+";");
							re_draw();
						},
						(di,i)->{}
					);
					return false;
				});
				cl1.addView(entry);
			}
		}

		if(have_any_record){
			View spacer=new View(start.this);
			spacer.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(110)));
			cl1.addView(spacer);
			sv2.addView(cl1);
		}else toast(t("Empty","خالی است"));

		HorizontalScrollView sv1=findViewById(R.id.sv1);
		sv1.removeAllViews();
		LinearLayout ll=new LinearLayout(start.this);
		ll.setOrientation(LinearLayout.HORIZONTAL);
		ll.setPadding(dp(14),0,dp(14),0);
		if(curr.equals("0")){
			ll.addView(top_path(new HashMap<String,String>(){{ put("id","0");put("title",t("Home","خانه")); }}));
		}else{
			ArrayList<HashMap<String,String>> list=new ArrayList<>();
			if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.M){
				list=DB.selrow("WITH RECURSIVE path AS (SELECT id,parent,title FROM cat WHERE id="+curr+" UNION ALL SELECT t.id,t.parent,t.title FROM cat t JOIN path a ON t.id=a.parent) SELECT id,title FROM path;");
				if(list.isEmpty())
					toast(t("Path error","خطا در مسیر"));
			}else{
				String current=curr;
				int recursive=32;
				while(!current.equals("0")){
					if(--recursive<0) break;
					HashMap<String,String> row=DB.se1row("SELECT id,parent,title FROM cat WHERE id="+current+";");
					if(!row.isEmpty()){
						current=row.get("parent");
						list.add(row);
					}
				}
			}
			Collections.reverse(list);
			if(!list.isEmpty()){
				ll.addView(top_path(new HashMap<String,String>(){{ put("id","0");put("title",t("Home","خانه")); }}));
				for(HashMap<String,String> row:list){
					ll.addView(top_path(row));
				}
			}else toast(t("Path is empty","مسیر خالی است"));
		}
		sv1.addView(ll);
	}

	public LinearLayout fieldCard(String labelText){
		LinearLayout card=new LinearLayout(this);
		card.setOrientation(LinearLayout.VERTICAL);
		card.setPadding(dp(16),dp(13),dp(16),dp(13));
		LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
		lp.setMargins(0,0,0,dp(11));
		card.setLayoutParams(lp);
		ViewCompat.setBackground(card,rounded(C_SURFACE,C_BORDER,16));
		AppCompatTextView lab=new AppCompatTextView(this);
		lab.setText(labelText);
		lab.setTextColor(C_MUTED);
		lab.setTextSize(11.5f);
		lab.setTypeface(Typeface.DEFAULT_BOLD);
		LinearLayout.LayoutParams lab_lp=new LinearLayout.LayoutParams(-1,-2);
		lab_lp.setMargins(0,0,0,dp(6));
		lab.setLayoutParams(lab_lp);
		card.addView(lab);
		return card;
	}

	public void stylePlainInput(AppCompatEditText et){
		et.setTextColor(C_TEXT);
		et.setHintTextColor(C_HINT);
		et.setTextSize(15);
		et.setPadding(0,dp(2),0,dp(2));
		ViewCompat.setBackground(et,new ColorDrawable(Color.TRANSPARENT));
		et.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
	}

	public AppCompatButton textAction(String text){
		AppCompatButton b=new AppCompatButton(this);
		b.setText(text);
		b.setAllCaps(false);
		b.setTextSize(13);
		b.setTypeface(Typeface.DEFAULT_BOLD);
		b.setTextColor(dark_theme?C_TEXT:C_ACCENT);
		b.setPadding(dp(10),dp(6),dp(10),dp(6));
		b.setMinWidth(0);
		b.setMinimumWidth(0);
		b.setMinHeight(0);
		b.setMinimumHeight(0);
		ViewCompat.setBackground(b,new ColorDrawable(Color.TRANSPARENT));
		b.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
		return b;
	}

	public void openCard(HashMap<String,String> row){
		ConstraintLayout ol_card=overlay();
		ol_card.setBackgroundColor(C_BG);

		ScrollView scroll=new ScrollView(this);
		scroll.setId(ViewCompat.generateViewId());
		scroll.setLayoutParams(new ConstraintLayout.LayoutParams(-1,0));

		LinearLayout cardll=new LinearLayout(this);
		cardll.setOrientation(LinearLayout.VERTICAL);
		cardll.setPadding(dp(4),dp(4),dp(4),dp(4));
		cardll.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
			cardll.setLayoutDirection(fa_lang?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);

		LinearLayout dhead=new LinearLayout(this);
		dhead.setOrientation(LinearLayout.HORIZONTAL);
		dhead.setGravity(Gravity.CENTER_VERTICAL);
		LinearLayout.LayoutParams dh_lp=new LinearLayout.LayoutParams(-1,-2);
		dh_lp.setMargins(0,0,0,dp(16));
		dhead.setLayoutParams(dh_lp);
		LinearLayout tile=new LinearLayout(this);
		tile.setGravity(Gravity.CENTER);
		tile.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(56)));
		ViewCompat.setBackground(tile,rounded(C_TILE,0,15));
		AppCompatImageView icon=new AppCompatImageView(this);
		icon.setLayoutParams(new ViewGroup.LayoutParams(dp(30),dp(30)));
		icon.setImageResource(R.drawable.card);
		icon.setColorFilter(dark_theme?C_TEXT:C_ACCENT,PorterDuff.Mode.SRC_IN);
		tile.addView(icon);
		dhead.addView(tile);
		AppCompatTextView dtitle=new AppCompatTextView(this);
		LinearLayout.LayoutParams dt_lp=new LinearLayout.LayoutParams(0,-2,1f);
		dt_lp.setMargins(dp(14),0,dp(14),0);
		dtitle.setLayoutParams(dt_lp);
		dtitle.setText(toStr(row.get("title")));
		dtitle.setTextColor(C_TEXT);
		dtitle.setTextSize(20);
		dtitle.setTypeface(Typeface.DEFAULT_BOLD);
		dhead.addView(dtitle);
		cardll.addView(dhead);

		// عنوان
		LinearLayout title_card=fieldCard(t("Title","عنوان"));
		AppCompatEditText card_title=new AppCompatEditText(this);
		card_title.setSingleLine(true);
		card_title.setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
		card_title.setText(toStr(row.get("title")));
		stylePlainInput(card_title);
		title_card.addView(card_title);
		cardll.addView(title_card);

		// نام کاربری یا ایمیل
		LinearLayout user_card=fieldCard(t("Username","نام کاربری"));
		AppCompatEditText card_user=new AppCompatEditText(this);
		card_user.setSingleLine(true);
		card_user.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
		card_user.setHint(t("Email or username","ایمیل یا نام کاربری"));
		String user_txt=toStr(row.get("user"));
		if(user_txt.length()>0)
			card_user.setText(crypt.dec(user_txt,KV("m_key"),KV("m_salt"),KV("m_iv")));
		stylePlainInput(card_user);
		LinearLayout user_row=new LinearLayout(this);
		user_row.setOrientation(LinearLayout.HORIZONTAL);
		user_row.setGravity(Gravity.CENTER_VERTICAL);
		card_user.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
		user_row.addView(card_user);
		AppCompatButton btn_copy_user=textAction(t("Copy","کپی"));
		btn_copy_user.setOnClickListener(v2->copy_to_clipboard(card_user.getText().toString(),t("Copied","کپی شد")));
		user_row.addView(btn_copy_user);
		user_card.addView(user_row);
		cardll.addView(user_card);

		// رمز عبور با نمایش، کپی و نوار قدرت
		LinearLayout pw_card=fieldCard(t("Password","رمز عبور"));
		AppCompatEditText card_pw=new AppCompatEditText(this);
		card_pw.setSingleLine(true);
		card_pw.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
		card_pw.setLongClickable(false);
		card_pw.setTextIsSelectable(false);
		String pw_txt=toStr(row.get("pw"));
		if(pw_txt.length()>0)
			card_pw.setText(crypt.dec(pw_txt,KV("m_key"),KV("m_salt"),KV("m_iv")));
		stylePlainInput(card_pw);
		LinearLayout pw_row=new LinearLayout(this);
		pw_row.setOrientation(LinearLayout.HORIZONTAL);
		pw_row.setGravity(Gravity.CENTER_VERTICAL);
		card_pw.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
		pw_row.addView(card_pw);
		pw_card.addView(pw_row);

		LinearLayout strength=new LinearLayout(this);
		strength.setOrientation(LinearLayout.HORIZONTAL);
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
			strength.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
		LinearLayout.LayoutParams str_lp=new LinearLayout.LayoutParams(-1,dp(4));
		str_lp.setMargins(0,dp(10),0,dp(4));
		strength.setLayoutParams(str_lp);
		final View[] segments=new View[5];
		for(int i=0;i<5;i++){
			View seg=new View(this);
			LinearLayout.LayoutParams seg_lp=new LinearLayout.LayoutParams(0,-1,1f);
			seg_lp.setMargins(i==0?0:dp(4),0,0,0);
			seg.setLayoutParams(seg_lp);
			segments[i]=seg;
			strength.addView(seg);
		}
		Runnable update_strength=()->{
			String pw=toStr(card_pw.getText());
			int score=0;
			if(pw.length()>=8) score++;
			if(pw.length()>=14) score++;
			if(pw.matches(".*[a-z].*")&&pw.matches(".*[A-Z].*")) score++;
			if(pw.matches(".*[0-9].*")) score++;
			if(pw.matches(".*[^A-Za-z0-9].*")) score++;
			for(int i=0;i<5;i++)
				segments[i].setBackgroundColor(i<score?(dark_theme?0xFFFFFFFF:C_ACCENT):C_BORDER);
		};
		update_strength.run();
		card_pw.addTextChangedListener(new TextWatcher(){
			public void beforeTextChanged(CharSequence cs,int a,int b,int c){}
			public void onTextChanged(CharSequence cs,int a,int b,int c){ update_strength.run(); }
			public void afterTextChanged(Editable e){}
		});
		pw_card.addView(strength);

		final boolean[] pw_shown={false};
		AppCompatButton btn_show=textAction(t("Show","نمایش"));
		btn_show.setOnClickListener(v2->{
			pw_shown[0]=!pw_shown[0];
			int pos=card_pw.getSelectionStart();
			card_pw.setInputType(pw_shown[0]
				?InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
				:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
			btn_show.setText(pw_shown[0]?t("Hide","پنهان"):t("Show","نمایش"));
			if(pos>=0&&pos<=card_pw.getText().length()) card_pw.setSelection(pos);
		});
		AppCompatButton btn_copy_pw=textAction(t("Copy","کپی"));
		btn_copy_pw.setOnClickListener(v2->copy_to_clipboard(card_pw.getText().toString(),t("Copied","کپی شد")));
		pw_row.addView(btn_copy_pw);
		pw_row.addView(btn_show);
		cardll.addView(pw_card);

		// کد دومرحله‌ای
		String totp_enc=toStr(row.get("totp"));
		final String totp_dec=totp_enc.length()>7?crypt.dec(totp_enc,KV("m_key"),KV("m_salt"),KV("m_iv")):"";
		LinearLayout totp_card=fieldCard(t("Two-factor code","کد دومرحله‌ای"));

		LinearLayout code_row=new LinearLayout(this);
		code_row.setOrientation(LinearLayout.HORIZONTAL);
		code_row.setGravity(Gravity.CENTER_VERTICAL);
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
			code_row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
		AppCompatTextView countdown=new AppCompatTextView(this);
		countdown.setLayoutParams(new LinearLayout.LayoutParams(dp(44),dp(44)));
		countdown.setGravity(Gravity.CENTER);
		countdown.setTextColor(dark_theme?C_TEXT:C_ACCENT);
		countdown.setTextSize(14);
		countdown.setTypeface(Typeface.DEFAULT_BOLD);
		GradientDrawable ring=new GradientDrawable();
		ring.setShape(GradientDrawable.OVAL);
		ring.setColor(Color.TRANSPARENT);
		ring.setStroke(Math.max(1,dp(2)),dark_theme?0xFFFFFFFF:C_ACCENT);
		ViewCompat.setBackground(countdown,ring);
		code_row.addView(countdown);
		AppCompatButton totpb_curr=new AppCompatButton(this);
		LinearLayout.LayoutParams tc_lp=new LinearLayout.LayoutParams(0,-2,1f);
		tc_lp.setMargins(dp(14),0,0,0);
		totpb_curr.setLayoutParams(tc_lp);
		totpb_curr.setTextSize(30f);
		totpb_curr.setTypeface(Typeface.DEFAULT_BOLD);
		totpb_curr.setTextColor(C_TEXT);
		totpb_curr.setGravity(Gravity.CENTER);
		ViewCompat.setBackground(totpb_curr,new ColorDrawable(Color.TRANSPARENT));
		code_row.addView(totpb_curr);

		LinearLayout prev_next=new LinearLayout(this);
		prev_next.setOrientation(LinearLayout.HORIZONTAL);
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
			prev_next.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
		AppCompatButton totpb_old=textAction("");
		totpb_old.setTextColor(C_MUTED);
		AppCompatButton totpb_next=textAction("");
		totpb_next.setTextColor(C_MUTED);
		prev_next.addView(totpb_old);
		prev_next.addView(totpb_next);

		Runnable totp_run=new Runnable(){@Override public void run(){
			int ts=(int)Math.floorDiv(System.currentTimeMillis(),1000);
			int curr=ts/30;
			countdown.setText(String.valueOf(30-ts%30));
			String totp_old_txt=totp(totp_dec,curr-1);
			totpb_old.setText(totp_old_txt);
			totpb_old.setOnClickListener(v2->copy_to_clipboard(totp_old_txt,t("Copied","کپی شد")));
			String totp_curr_txt=totp(totp_dec,curr);
			totpb_curr.setText(totp_curr_txt.length()==6
				?totp_curr_txt.substring(0,3)+"  "+totp_curr_txt.substring(3):totp_curr_txt);
			totpb_curr.setOnClickListener(v2->copy_to_clipboard(totp_curr_txt,t("Copied","کپی شد")));
			String totp_next_txt=totp(totp_dec,curr+1);
			totpb_next.setText(totp_next_txt);
			totpb_next.setOnClickListener(v2->copy_to_clipboard(totp_next_txt,t("Copied","کپی شد")));
			H.postDelayed(this,1000);
		}};
		AppCompatEditText card_totp=new AppCompatEditText(this);
		card_totp.setSingleLine(true);
		card_totp.setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
		card_totp.setHint(t("TOTP secret key","کلید کد دومرحله‌ای"));
		card_totp.setText(totp_dec);
		stylePlainInput(card_totp);
		card_totp.setTextSize(13);
		if(Pattern.matches("[0-9A-Z]{8,}",totp_dec)){
			totp_card.addView(code_row);
			card_totp.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
			card_totp.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
			prev_next.setGravity(Gravity.CENTER_VERTICAL);
			prev_next.addView(card_totp);
			totp_card.addView(prev_next);
			H.post(totp_run);
		}else{
			totp_card.addView(card_totp);
		}
		cardll.addView(totp_card);

		// یادداشت
		LinearLayout hint_card=fieldCard(t("Note","یادداشت"));
		AppCompatEditText card_hint=new AppCompatEditText(this);
		card_hint.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
		card_hint.setGravity(Gravity.TOP|Gravity.START);
		card_hint.setLines(4);
		card_hint.setMinLines(3);
		card_hint.setMaxLines(14);
		card_hint.setVerticalScrollBarEnabled(true);
		stylePlainInput(card_hint);
		String hint_txt=toStr(row.get("hint"));
		if(hint_txt.length()>0){
			String hint=crypt.dec(hint_txt,KV("m_key"),KV("m_salt"),KV("m_iv"));
			SpannableString spn=new SpannableString(hint);
			Linkify.addLinks(spn,Linkify.WEB_URLS);
			for(URLSpan span:spn.getSpans(0,hint.length(),URLSpan.class))
				spn.setSpan(new ForegroundColorSpan(dark_theme?0xFFFFFFFF:C_ACCENT),spn.getSpanStart(span),spn.getSpanEnd(span),Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
			card_hint.setText(spn);
			card_hint.setOnTouchListener((v,ev)->{
				if(ev.getAction()==MotionEvent.ACTION_UP){
					v.performClick();
					AppCompatEditText et=(AppCompatEditText)v;
					int offset=et.getOffsetForPosition(ev.getX(),ev.getY());
					Layout layout=et.getLayout();
					if(layout==null) return false;
					int line=layout.getLineForOffset(offset);
					int l_start=layout.getLineStart(line);
					int l_end=layout.getLineEnd(line);
					String text=et.getText().subSequence(l_start,l_end).toString();
					Matcher m2=Pattern.compile("(https?://\\S+)").matcher(text);
					if(m2.find()){
						alert(t("Open in browser?","در مرورگر باز شود؟"),
							(di,i)->{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(m2.group(1))));},
							(di,i)->{}
						);
						return true;
					}
				}
				return false;
			});
		}
		hint_card.addView(card_hint);
		cardll.addView(hint_card);

		AppCompatButton btn_ok=primaryBtn(t("Save","ذخیره"));
		btn_ok.setOnClickListener(v2->{
			ContentValues cv=new ContentValues();
			String title=toStr(card_title.getText());
			cv.put("title",title);
			String user=toStr(card_user.getText());
			cv.put("user",crypt.enc(user,KV("m_key"),KV("m_salt"),KV("m_iv")));
			String pw=toStr(card_pw.getText());
			cv.put("pw",crypt.enc(pw,KV("m_key"),KV("m_salt"),KV("m_iv")));
			String totp=toStr(card_totp.getText());
			cv.put("totp",crypt.enc(totp,KV("m_key"),KV("m_salt"),KV("m_iv")));
			String hint=toStr(card_hint.getText());
			cv.put("hint",crypt.enc(hint,KV("m_key"),KV("m_salt"),KV("m_iv")));
			String rid=toStr(row.get("rowid"));
			if(DB.upd("pw",cv,"rowid=?",new String[]{rid})>-1){
				prevent_back=false;
				root.removeView(ol_card);
				re_draw();
			}else toast(t("Error","خطا"));
			H.removeCallbacks(totp_run);
		});
		cardll.addView(btn_ok);
		AppCompatButton btn_exit=primaryBtn(t("Exit","خروج"));
		btn_exit.setTextColor(C_TEXT);
		ViewCompat.setBackground(btn_exit,rounded(C_SURFACE,C_BORDER,12));
		LinearLayout.LayoutParams ex_lp=new LinearLayout.LayoutParams(-1,-2);
		ex_lp.setMargins(0,dp(11),0,0);
		btn_exit.setLayoutParams(ex_lp);
		btn_exit.setOnClickListener(v2->{
			H.removeCallbacks(totp_run);
			prevent_back=false;
			root.removeView(ol_card);
		});
		cardll.addView(btn_exit);

		scroll.addView(cardll);
		ol_card.addView(scroll);
		ConstraintSet cset=new ConstraintSet();
		cset.clone(ol_card);
		cset.connect(scroll.getId(),ConstraintSet.TOP,ConstraintSet.PARENT_ID,ConstraintSet.TOP);
		cset.connect(scroll.getId(),ConstraintSet.BOTTOM,ConstraintSet.PARENT_ID,ConstraintSet.BOTTOM);
		cset.connect(scroll.getId(),ConstraintSet.START,ConstraintSet.PARENT_ID,ConstraintSet.START);
		cset.connect(scroll.getId(),ConstraintSet.END,ConstraintSet.PARENT_ID,ConstraintSet.END);
		cset.applyTo(ol_card);
		root.addView(ol_card);
		prevent_back=true;
	}

	public Button top_path(HashMap<String,String> row){
		MaterialButton b=new MaterialButton(this);
		LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(38));
		lp.setMargins(dp(4),dp(4),dp(4),dp(4));
		b.setLayoutParams(lp);
		b.setPadding(dp(16),0,dp(16),0);
		b.setMinWidth(0);
		b.setMinimumWidth(0);
		b.setMinHeight(0);
		b.setMinimumHeight(0);
		b.setTextSize(13.5f);
		b.setAllCaps(false);
		boolean is_home=toStr(row.get("id")).equals("0");
		boolean is_curr=toStr(row.get("id")).equals(KV("path"));
		b.setText(row.get("title"));
		b.setTextColor(is_curr?C_ON_ACCENT:C_MUTED);
		b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(is_curr?C_ACCENT:C_SURFACE));
		b.setStrokeColor(android.content.res.ColorStateList.valueOf(C_BORDER));
		b.setStrokeWidth(Math.max(1,dp(1)));
		b.setCornerRadius(dp(999));
		b.setOnClickListener(v1->{
			KV("path",toStr(row.get("id")));
			re_draw();
		});
		if(is_home){
			b.setOnLongClickListener(v1->{
				try{
					startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("tg://resolve?domain=cy"+"ru5x")));
				}catch(Exception ignored){}
				return false;
			});
		}
		return b;
	}

	public void center_it(ConstraintLayout cl,LinearLayout ll){
		ConstraintSet cset=new ConstraintSet();
		cset.clone(cl);
		cset.centerHorizontally(ll.getId(),ConstraintSet.PARENT_ID);
		cset.centerVertically(ll.getId(),ConstraintSet.PARENT_ID);
		cset.applyTo(cl);
	}

	public void flash_btn(AppCompatButton btn){
		Drawable bg=btn.getBackground();
		if(bg instanceof ColorDrawable){
			int old=((ColorDrawable)bg).getColor();
			H.postDelayed(()->{ btn.setBackgroundColor(old); },100);
			btn.setBackgroundColor(0xFFEFEFEF);
		}
	}

	public String totp(String str,int i){
		try{
			byte[] key=Base32.decode(str);
			byte[] data=ByteBuffer.allocate(8).putLong(i).array();
			HMac hmac=new HMac(new SHA1Digest());
			hmac.init(new KeyParameter(key));
			byte[] hash=new byte[hmac.getMacSize()];
			hmac.update(data,0,data.length);
			hmac.doFinal(hash,0);
			int offset=hash[hash.length-1] & 0xf;
			int binary=((hash[offset] & 0x7f)<<24) | ((hash[offset+1] & 0xff)<<16) | ((hash[offset+2] & 0xff)<<8) | (hash[offset+3] & 0xff);
			return String.format("%06d",binary%1000000);
		}catch(Exception e){ return ""; }
	}

}
