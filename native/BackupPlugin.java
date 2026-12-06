package com.khani.group;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@CapacitorPlugin(name = "Backup")
public class BackupPlugin extends Plugin {
  @PluginMethod
  public void save(PluginCall call) {
    String name = call.getString("name", "KHANI-GROUP-data.json");
    String data = call.getString("data", "");
    try {
      byte[] bytes = data.getBytes(StandardCharsets.UTF_8);
      String path;
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        ContentResolver cr = getContext().getContentResolver();
        Uri collection = MediaStore.Files.getContentUri("external");
        Uri target = null;
        Cursor c = cr.query(collection, new String[]{MediaStore.MediaColumns._ID},
            MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + "=?",
            new String[]{name, "Documents/KHANI-GROUP/"}, null);
        if (c != null) {
          if (c.moveToFirst()) target = ContentUris.withAppendedId(collection, c.getLong(0));
          c.close();
        }
        OutputStream os = null;
        if (target != null) {
          try { os = cr.openOutputStream(target, "wt"); } catch (Exception e) { os = null; }
        }
        if (os == null) {
          ContentValues v = new ContentValues();
          v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
          v.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
          v.put(MediaStore.MediaColumns.RELATIVE_PATH, "Documents/KHANI-GROUP");
          target = cr.insert(collection, v);
          if (target == null) throw new Exception("insert failed");
          os = cr.openOutputStream(target, "wt");
        }
        os.write(bytes);
        os.close();
        path = "Documents/KHANI-GROUP/" + name;
      } else {
        File f = new File(getContext().getExternalFilesDir(null), name);
        FileOutputStream fos = new FileOutputStream(f);
        fos.write(bytes);
        fos.close();
        path = f.getAbsolutePath();
      }
      JSObject r = new JSObject();
      r.put("path", path);
      call.resolve(r);
    } catch (Exception e) {
      call.reject(String.valueOf(e.getMessage()));
    }
  }
}
