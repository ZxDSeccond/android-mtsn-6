package com.mtsn6solok.absen;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "WhatsAppLauncher")
public class WhatsAppLauncherPlugin extends Plugin {
    @PluginMethod
    public void open(PluginCall call) {
        String phone = call.getString("phone");
        String message = call.getString("message");

        if (phone == null || !phone.matches("[0-9]{7,15}") || message == null) {
            call.reject("Nomor WhatsApp atau pesan tidak valid.");
            return;
        }

        Uri uri = Uri.parse("https://wa.me/" + phone)
            .buildUpon()
            .appendQueryParameter("text", message)
            .build();

        String[] packages = {"com.whatsapp", "com.whatsapp.w4b"};
        for (String packageName : packages) {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.setPackage(packageName);
            try {
                getContext().startActivity(intent);
                call.resolve();
                return;
            } catch (ActivityNotFoundException ignored) {
                // Try the next installed WhatsApp variant.
            }
        }

        try {
            getContext().startActivity(new Intent(Intent.ACTION_VIEW, uri));
            call.resolve();
        } catch (ActivityNotFoundException error) {
            call.reject("WhatsApp atau browser tidak tersedia.", error);
        }
    }
}
