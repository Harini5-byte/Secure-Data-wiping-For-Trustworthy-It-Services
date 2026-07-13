package com.svbec.wiping.util;

import com.svbec.wiping.entity.WipeStandard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.*;
import java.security.SecureRandom;

/**
 * Demo-grade secure erasure engine.
 *
 * IMPORTANT SCOPE NOTE: this engine only ever overwrites files inside a
 * sandboxed working directory ("app.wipe.storage-root") that this application
 * owns and creates itself. It never touches raw block devices, arbitrary
 * paths supplied by a client, or any file outside the sandbox. This mirrors
 * how a real ITAD (IT Asset Disposition) platform is architected in
 * practice: a physical wiping agent/appliance performs the low-level device
 * overwrite, and a central web application (like this one) tracks the job,
 * verifies results, and issues the audit trail / certificate. The overwrite
 * pattern logic below (multi-pass, DoD 5220.22-M style pass sequence,
 * NIST 800-88 single-pass) is the same conceptual algorithm real wiping
 * tools use, applied here to sandboxed demo files for teaching/demo purposes.
 */
@Component
public class SecureWipeEngine {

    @Value("${app.wipe.storage-root}")
    private String storageRoot;

    private final SecureRandom random = new SecureRandom();

    public Path resolveSandboxTarget(String relativeName) throws IOException {
        Path root = Paths.get(storageRoot).toAbsolutePath().normalize();
        Files.createDirectories(root);
        Path target = root.resolve(relativeName).normalize();
        if (!target.startsWith(root)) {
            throw new SecurityException("Target path escapes the sandbox root");
        }
        return target;
    }

    public Path createDemoTargetFile(String relativeName, long sizeBytes) throws IOException {
        Path target = resolveSandboxTarget(relativeName);
        Files.createDirectories(target.getParent());
        byte[] buffer = new byte[8192];
        try (RandomAccessFile raf = new RandomAccessFile(target.toFile(), "rw")) {
            long written = 0;
            while (written < sizeBytes) {
                random.nextBytes(buffer);
                int toWrite = (int) Math.min(buffer.length, sizeBytes - written);
                raf.write(buffer, 0, toWrite);
                written += toWrite;
            }
        }
        return target;
    }

    public String hashFile(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        return HashUtil.sha256(bytes);
    }

    /**
     * Overwrites the target file's bytes according to the given standard's
     * pass sequence, then deletes it. Returns the number of passes performed.
     */
    public int wipe(Path target, WipeStandard standard) throws IOException {
        if (!Files.exists(target)) {
            throw new IOException("Target file does not exist: " + target);
        }
        long size = Files.size(target);
        int passes = standard.getPasses();

        try (RandomAccessFile raf = new RandomAccessFile(target.toFile(), "rw")) {
            for (int pass = 0; pass < passes; pass++) {
                raf.seek(0);
                byte fillByte = patternForPass(standard, pass);
                writePass(raf, size, fillByte, standard, pass);
            }
            raf.getFD().sync();
        }
        Files.delete(target);
        return passes;
    }

    private byte patternForPass(WipeStandard standard, int passIndex) {
        return switch (standard) {
            case DOD_5220_22_M -> passIndex == 0 ? (byte) 0x00 : passIndex == 1 ? (byte) 0xFF : (byte) 0x00;
            case SINGLE_PASS_ZERO, NIST_800_88_CLEAR, NIST_800_88_PURGE -> (byte) 0x00;
        };
    }

    private void writePass(RandomAccessFile raf, long size, byte fillByte, WipeStandard standard, int passIndex) throws IOException {
        byte[] buffer = new byte[8192];
        boolean randomPass = standard == WipeStandard.DOD_5220_22_M && passIndex == 2; // final DoD pass uses random data
        long written = 0;
        while (written < size) {
            int chunk = (int) Math.min(buffer.length, size - written);
            if (randomPass) {
                random.nextBytes(buffer);
            } else {
                java.util.Arrays.fill(buffer, 0, chunk, fillByte);
            }
            raf.write(buffer, 0, chunk);
            written += chunk;
        }
    }
}
