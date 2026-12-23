package com.davidge.incometax;
import android.content.*;
public class Boot extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) { Rem.schedule(c); }
}
