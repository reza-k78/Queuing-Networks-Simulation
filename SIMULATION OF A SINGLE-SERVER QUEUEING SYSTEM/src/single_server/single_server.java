package single_server;

import java.util.Random;

public class single_server {
    static final int Q_LIMIT = 100;
    static final int BUSY = 1;
    static final int IDLE = 0;
    int next_event_type, num_custs_delayed, num_delays_required, num_events,
            num_in_q, server_status;
    float area_num_in_q, area_server_status, mean_interarrival, mean_service,
            sim_time, time_last_event,
            total_of_delays;
    float[] time_arrival = new float[Q_LIMIT + 1];
    float[] time_next_event = new float[3];

    Random random = new Random();

    public void run() {
        num_events = 2;
        mean_interarrival = 1.0F;
        mean_service = 0.5F;
        num_delays_required = 1000;

        initialize();
        while (num_custs_delayed < num_delays_required) {
            timing();
            update_time_avg_stats();
            switch (next_event_type) {
                case 1:
                    arrive();
                    break;
                case 2:
                    depart();
                    break;
            }
        }
        report();
    }

    void initialize() {
        sim_time = 0.0F;
        server_status = IDLE;
        num_in_q = 0;
        time_last_event = 0.0F;
        num_custs_delayed = 0;
        total_of_delays = 0.0F;
        area_num_in_q = 0.0F;
        area_server_status = 0.0F;
        time_next_event[1] = sim_time + expon_generator(mean_interarrival);
        time_next_event[2] = (float) 1.0e+30;
    }

    void timing() {
        int i;
        float min_time_next_event = (float) 1.0e+29;
        next_event_type = 0;

        for (i = 1; i <= num_events; ++i)
            if (time_next_event[i] < min_time_next_event) {
                min_time_next_event = time_next_event[i];
                next_event_type = i;
            }

        if (next_event_type == 0) {

            System.out.printf("\nEvent list empty at time %f", sim_time);
            System.exit(1);
        }

        sim_time = min_time_next_event;
    }

    void arrive() {
        float delay;

        time_next_event[1] = sim_time + expon_generator(mean_interarrival);

        if (server_status == BUSY) {

            ++num_in_q;

            if (num_in_q > Q_LIMIT) {

                System.out.printf("\nOverflow of the array time_arrival at");
                System.out.printf(" time %f", sim_time);
                System.exit(2);
            }

            time_arrival[num_in_q] = sim_time;
        } else {

            delay = 0.0F;
            total_of_delays += delay;

            ++num_custs_delayed;
            server_status = BUSY;

            time_next_event[2] = sim_time + expon_generator(mean_service);
        }
    }

    void depart() {
        int i;
        float delay;

        if (num_in_q == 0) {

            server_status = IDLE;
            time_next_event[2] = (float) 1.0e+30;
        } else {

            --num_in_q;

            delay = sim_time - time_arrival[1];
            total_of_delays += delay;

            ++num_custs_delayed;
            time_next_event[2] = sim_time + expon_generator(mean_service);

            for (i = 1; i <= num_in_q; ++i)
                time_arrival[i] = time_arrival[i + 1];
        }
    }

    void report() {
        System.out.printf("\n\nAverage delay in queue%11.3f minutes\n\n",
                total_of_delays / num_custs_delayed);
        System.out.printf("Average number in queue%10.3f\n\n",
                area_num_in_q / sim_time);
        System.out.printf("Server utilization%15.3f\n\n",
                area_server_status / sim_time);
        System.out.printf("Time simulation ended%12.3f minutes", sim_time);
    }

    void update_time_avg_stats() {
        float time_since_last_event;

        time_since_last_event = sim_time - time_last_event;
        time_last_event = sim_time;

        area_num_in_q += num_in_q * time_since_last_event;

        area_server_status += server_status * time_since_last_event;
    }

    float expon_generator(float mean) {
        return (float) (-mean * Math.log(random.nextDouble()));
    }
}
