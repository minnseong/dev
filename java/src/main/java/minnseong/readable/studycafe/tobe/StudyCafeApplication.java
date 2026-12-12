package minnseong.readable.studycafe.tobe;

import minnseong.readable.studycafe.tobe.io.provider.LockerPassFileReader;
import minnseong.readable.studycafe.tobe.io.provider.SeatPassFileReader;
import minnseong.readable.studycafe.tobe.provider.LockerPassProvider;
import minnseong.readable.studycafe.tobe.provider.SeatPassProvider;

public class StudyCafeApplication {

    public static void main(String[] args) {
        SeatPassProvider seatPassProvider = new SeatPassFileReader();
        LockerPassProvider lockerPassProvider = new LockerPassFileReader();

        StudyCafePassMachine studyCafePassMachine = new StudyCafePassMachine(seatPassProvider, lockerPassProvider);
        studyCafePassMachine.run();
    }

}
