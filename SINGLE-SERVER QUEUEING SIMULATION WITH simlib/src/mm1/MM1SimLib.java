package src.mm1;


import simlib.collection.*;
import simlib.elements.*;

import simlib.SimLib;

public class MM1SimLib {

    // defining required resources and queues
    private static Resource<Customer> server;
    private static Queue<Customer> queueServer;
    private static DiscreteStat delays;

    // input parameters
    private float meanInterarrival = 1.0F;
    private float meanService = 0.5F;
    private int numDelaysRequired = 1000;

    private int numCustsDelayed;

    private static final byte EVENT_ARRIVAL = 1;
    private static final byte EVENT_DEPARTURE = 2;
    private static final byte STREAM_INTERARRIVAL = 1;
    private static final byte STREAM_SERVICE = 2;

    // Class representing customers in the server queue
    static class Customer {
        private float arrival;

        public Customer(float time){
            arrival = time;
        }

        public float getArrival() {
            return arrival;
        }
    }
    

    public static void main(String[] args) {
        MM1SimLib simulator = new MM1SimLib();
        simulator.run();
    }

    public MM1SimLib() {
        initialize();
    }

    // method that runs the simulation
    public void run(){
        while (numCustsDelayed < numDelaysRequired) {
            SimLib.timing();

            switch (SimLib.eventType) {
                case EVENT_ARRIVAL:
                    arrive();
                    break;
                case EVENT_DEPARTURE:
                    depart();
                    break;
            }
        }

        report();
    }

    // initializer method
    void initialize() {
        server = new Resource<>("Server");
        queueServer = new Queue<>("server queue");
        delays = new DiscreteStat("queueing delay");
        numCustsDelayed = 0;

        System.out.printf("Single-server queueing system using simlib\n\n");
        System.out.printf("Mean interarrival time%11.3f minutes\n\n", meanInterarrival);
        System.out.printf("Mean service time%16.3f minutes\n\n", meanService);
        System.out.printf("Number of customers%14d\n\n\n", numDelaysRequired);

        SimLib.initSimlib();
        SimLib.eventSchedule(SimLib.simTime+SimLib.expon(meanInterarrival, STREAM_INTERARRIVAL), EVENT_ARRIVAL);
    }

    private void arrive(){
        SimLib.eventSchedule(SimLib.simTime+SimLib.expon(meanInterarrival, STREAM_INTERARRIVAL), EVENT_ARRIVAL);

        if (server.isIdle()) {
            delays.record(0);
            ++numCustsDelayed;
            server.emplace(new Customer(0));
            SimLib.eventSchedule(SimLib.simTime+SimLib.expon(meanService, STREAM_SERVICE), EVENT_DEPARTURE);
        } else {
            queueServer.offer(new Customer(SimLib.simTime));
        }
    }

    private void depart(){
        if (queueServer.size() != 0) {
            Customer customer = queueServer.poll();
            delays.record(SimLib.simTime-customer.getArrival());
            ++numCustsDelayed;
            SimLib.eventSchedule(SimLib.simTime+SimLib.expon(meanService, STREAM_SERVICE), EVENT_DEPARTURE);
        } else {
            server.remove();
        }
    }

    private void report(){
        System.out.println("\nDelays in queue, in minutes:\nAverage:"+delays.getAverage()+"\tNumber of values:"
                +delays.getRequest()+"\tMaximum:"+delays.getMax()+"\tMinimum:"+delays.getMin());
        System.out.println("\nQueue length (1) and server utilization (2):"+queueServer.getAvgSize()+",\t"+server.getAverage());
        System.out.printf("\nTime simulation ended:%12.3f minutes:", SimLib.simTime);
    }
}
