package com.samiti.app.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.samiti.app.models.Member;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvExporter {
    public static void exportMembersToCsv(Context context, List<Member> members) throws IOException {
        File file = new File(context.getCacheDir(), "samiti_members.csv");
        try (FileWriter writer = new FileWriter(file)) {
            writer.append("Membership No,Full Name,Guardian Name,Mobile,DOB,Gender,Village,District,State,Address,Joining Date,Status\n");
            for (Member m : members) {
                writer.append(escape(m.membershipNumber)).append(',')
                        .append(escape(m.fullName)).append(',')
                        .append(escape(m.guardianName)).append(',')
                        .append(escape(m.mobileNumber)).append(',')
                        .append(escape(m.dateOfBirth)).append(',')
                        .append(escape(m.gender)).append(',')
                        .append(escape(m.village)).append(',')
                        .append(escape(m.district)).append(',')
                        .append(escape(m.state)).append(',')
                        .append(escape(m.fullAddress)).append(',')
                        .append(escape(m.joiningDate)).append(',')
                        .append(escape(m.status)).append('\n');
            }
        }
        Uri uri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file
        );
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, "Export Members CSV"));
    }

    private static String escape(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
