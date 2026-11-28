package io.github.mgss.lock;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public final class BundlePatcherObfuscatedTest {
    private static final String TAIL = "return new ys,b[k[766]]=ys,b;";
    public static void main(String[] args) throws Exception {
        String source = BundlePatcher.readWxa(args[0], "/js/game.js");
        String controller = new String(Files.readAllBytes(Paths.get(args[1])), StandardCharsets.UTF_8);
        String ghost = new String(Files.readAllBytes(Paths.get(args[2])), StandardCharsets.UTF_8);
        String patched = BundlePatcher.patch(source, controller, ghost);
        require(BundlePatcher.ghostCompatible(source), "Version 117 ghost signatures missing");
        int insertion = source.indexOf(TAIL);
        String injected = patched.substring(insertion, patched.length() - source.length() + insertion);
        require((patched.substring(0, insertion) + patched.substring(insertion + injected.length())).equals(source), "Original bundle changed");
        for (String binding : new String[] {
            "resources.prototype.ggd", "resources.prototype.esy", "resources.prototype.tzx",
            "wallet.prototype.nya", "player.vpy", "data.instance.odb.cde", "facade.vly", "next.rnk",
            "Ghost.prototype, 'noz'", "manager.instance.ikw", "actor.wug", "{ ueb: null }",
            "actor.fqn", "actor.vmm", "actor.ynu", "actor.tgr()", "actor.ery = attack",
            "actor.rqb = cap", "actor.lhm = 1", "actor.lmn = 1", "actor.irs = false",
            "actor.dgu = speed", "actor.kkl = 0", "actor.wxg", "events.instance.lta(events.instance.brv)",
            "})(zk, BF, yI, Bh, xZ, BR, AH,", "})(At, wS, BR, BM,"
        }) require(injected.contains(binding), "Missing binding: " + binding);
        require(injected.contains("ghostAvailable: true"), "Ghost state keys changed");
        String changed = source.replace("this[b[402]]=1,this[b[919]]=1", "this[b[402]]=0,this[b[919]]=1");
        String fallback = BundlePatcher.patch(changed, controller, ghost);
        require(!fallback.contains("root.__mgssGhost =") && fallback.contains("root.__mgssControl ="), "Ghost mismatch must preserve resource controls");
        rejects(() -> BundlePatcher.patch(source.replace("a=this[nP[1][1494]][a];return null==a?null:a", "return null"), controller, ghost));
        rejects(() -> BundlePatcher.patch(source.replace("this[h][c[134]]=i[g]", "this[h][c[134]]=0"), controller, ghost));
        rejects(() -> BundlePatcher.patch(source + TAIL, controller, ghost));
        require(BundlePatcher.patch("another game", controller, ghost) == null, "Other game patched");
        System.out.println("PASS: version 117 bindings, source preservation, independent ghost fallback and signature guards");
    }
    private interface Action { void run() throws Exception; }
    private static void rejects(Action action) throws Exception {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected validation failure");
    }
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
