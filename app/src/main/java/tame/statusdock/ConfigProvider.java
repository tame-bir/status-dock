package et.tame.statusdock;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/* JADX INFO: loaded from: classes.dex */
public class ConfigProvider extends ContentProvider {
    public static final String ACTION = "et.tame.statusdock.APPLY";
    public static final String AUTH = "et.tame.statusdock.config";
    public static final Uri URI = Uri.parse("content://et.tame.statusdock.config/settings");
    public static final Uri STATUS_URI = Uri.parse("content://et.tame.statusdock.config/status");
    public static final Uri APPS_URI = Uri.parse("content://et.tame.statusdock.config/apps");
    public static final Uri ICON_URI = Uri.parse("content://et.tame.statusdock.config/icon");

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("dock", 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Integer getInt(SharedPreferences sharedPreferences, String str) {
        Object obj = sharedPreferences.getAll().get(str);
        if (obj instanceof Boolean) {
            return Integer.valueOf(((Boolean) obj).booleanValue() ? 1 : 0);
        }
        if (obj instanceof Integer) {
            return (Integer) obj;
        }
        return null;
    }

    public static DockConfig load(Context context) {
        final SharedPreferences sharedPreferencesPrefs = prefs(context);
        return DockConfig.fromGetter(new Function() { // from class: et.tame.statusdock.ConfigProvider$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ConfigProvider.getInt(sharedPreferencesPrefs, (String) obj);
            }
        });
    }

    public static void save(Context context, DockConfig dockConfig) {
        SharedPreferences.Editor editorEdit = prefs(context).edit();
        Object[] objArrRow = dockConfig.row();
        for (int i = 0; i < objArrRow.length; i++) {
            editorEdit.putInt(DockConfig.COLUMNS[i], ((Integer) objArrRow[i]).intValue());
        }
        editorEdit.commit();
        context.getContentResolver().notifyChange(URI, null);
        context.sendBroadcast(new Intent(ACTION).setPackage("com.android.systemui"));
    }

    public static Map<String, int[]> loadRules(Context context) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (String str : prefs(context).getString("appRules", "").split("\n")) {
            String[] strArrSplit = str.split("\\|");
            if (strArrSplit.length == 3) {
                try {
                    linkedHashMap.put(strArrSplit[0], new int[]{Integer.parseInt(strArrSplit[1]), Integer.parseInt(strArrSplit[2])});
                } catch (NumberFormatException e) {
                }
            }
        }
        return linkedHashMap;
    }

    public static void saveRules(Context context, Map<String, int[]> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, int[]> entry : map.entrySet()) {
            sb.append(entry.getKey()).append('|').append(entry.getValue()[0]).append('|').append(entry.getValue()[1]).append('\n');
        }
        prefs(context).edit().putString("appRules", sb.toString()).commit();
        context.getContentResolver().notifyChange(URI, null);
        context.sendBroadcast(new Intent(ACTION).setPackage("com.android.systemui"));
    }

    @Override // android.content.ContentProvider
    public ParcelFileDescriptor openFile(Uri uri, String str) throws FileNotFoundException {
        if (!"icon".equals(uri.getLastPathSegment()) || !"r".equals(str)) {
            throw new FileNotFoundException();
        }
        return ParcelFileDescriptor.open(new File(getContext().getFilesDir(), "bubble.png"), 268435456);
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        if ("apps".equals(uri.getLastPathSegment())) {
            MatrixCursor matrixCursor = new MatrixCursor(new String[]{"pkg", "mode", "color"});
            for (Map.Entry<String, int[]> entry : loadRules(getContext()).entrySet()) {
                matrixCursor.addRow(new Object[]{entry.getKey(), Integer.valueOf(entry.getValue()[0]), Integer.valueOf(entry.getValue()[1])});
            }
            return matrixCursor;
        }
        DockConfig dockConfigLoad = load(getContext());
        MatrixCursor matrixCursor2 = new MatrixCursor(DockConfig.COLUMNS);
        matrixCursor2.addRow(dockConfigLoad.row());
        return matrixCursor2;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.content.ContentProvider
    public Bundle call(String str, String str2, Bundle bundle) {
        if (!"report".equals(str)) {
            return null;
        }
        int callingUid = Binder.getCallingUid();
        String[] packagesForUid = getContext().getPackageManager().getPackagesForUid(callingUid);
        int i = 0;
        if (packagesForUid != null) {
            int length = packagesForUid.length;
            int i2 = 0;
            while (i < length) {
                if ("com.android.systemui".equals(packagesForUid[i])) {
                    i2 = 1;
                }
                i++;
            }
            i = i2;
        }
        String nameForUid = getContext().getPackageManager().getNameForUid(callingUid);
        boolean z = (nameForUid == null || !nameForUid.contains("systemui")) ? i : 1;
        Log.i("TameDock", "report from uid " + callingUid + " name=" + nameForUid + " allowed=" + z + ": " + str2);
        if (z == 0) {
            throw new SecurityException("Only SystemUI may report status");
        }
        SharedPreferences.Editor editorEdit = prefs(getContext()).edit();
        if (str2 == null) {
            str2 = "Unknown";
        }
        editorEdit.putString("status", str2).putLong("statusAt", System.currentTimeMillis()).apply();
        getContext().getContentResolver().notifyChange(STATUS_URI, null);
        return Bundle.EMPTY;
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        return "vnd.android.cursor.item/vnd.et.tame.statusdock";
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        throw new SecurityException("Read only");
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        throw new SecurityException("Read only");
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        throw new SecurityException("Read only");
    }
}
