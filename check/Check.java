import dev.wrench.telly.RotationMath;
public class Check {
    static void eq(String n, double a, double b){ if(Math.abs(a-b)>1e-3){ System.out.println("FAIL "+n+" "+a+" != "+b); System.exit(1);} System.out.println("ok "+n);}
    public static void main(String[] a){
        eq("wrap190", RotationMath.wrapDegrees(190), -170);
        eq("wrap-190", RotationMath.wrapDegrees(-190), 170);
        eq("approachShort", RotationMath.approach(170, -170, 5), 175);
        eq("approachReach", RotationMath.approach(10, 12, 5), 12);
        eq("yawPlusZ", RotationMath.yawTo(0, 1), 0);
        eq("yawMinusX", RotationMath.yawTo(-1, 0), 90);
        eq("pitchDown", RotationMath.pitchTo(0, -1, 0.0001), 90);
        eq("pitchLevel", RotationMath.pitchTo(0, 0, 1), 0);
    }
}
