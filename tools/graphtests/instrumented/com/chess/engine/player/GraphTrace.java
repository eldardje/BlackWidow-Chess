package com.chess.engine.player;
import java.util.*;
public final class GraphTrace {
    public static final Map<String, List<String>> LAST = new HashMap<>();
    private static String side; private static StringBuilder cur;
    static void start(String s){ side=s; cur=new StringBuilder(); }
    static void hit(int n){ if(cur.length()>0) cur.append('-'); cur.append(n); }
    static void end(){ LAST.computeIfAbsent(side,k->new ArrayList<>()).add(cur.toString()); }
    public static String last(String s){ List<String> l=LAST.get(s); return l==null||l.isEmpty()?"":l.get(l.size()-1); }
    public static void clear(){ LAST.clear(); }
}
