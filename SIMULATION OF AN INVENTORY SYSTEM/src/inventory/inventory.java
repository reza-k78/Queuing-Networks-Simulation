package inventory;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;
import java.util.Scanner;

import static java.lang.System.exit;

public class inventory {
    int amount, bigs, initial_inv_level, inv_level, next_event_type, num_events,
            num_months, num_values_demand, smalls;
    float area_holding, area_shortage, holding_cost, incremental_cost, maxlag,
            mean_interdemand, minlag, setup_cost,
            shortage_cost, sim_time, time_last_event,
            total_ordering_cost;
    float[] prob_distrib_demand = new float[26];
    float[] time_next_event = new float[5];

    Path currentPath = Paths.get(System.getProperty("user.dir"));
    Path inputFile = Paths.get(currentPath.toString(), "files", "inv.in");
    Scanner infile = new Scanner(new File(inputFile.toString()));
    Random random = new Random();

    public inventory() throws FileNotFoundException {
    }

    public void run() {
        int i, num_policies;
        num_events = 4;
        initial_inv_level = infile.nextInt();
        num_months = infile.nextInt();
        num_policies = infile.nextInt();
        num_values_demand = infile.nextInt();
        mean_interdemand = infile.nextFloat();
        setup_cost = infile.nextFloat();
        incremental_cost = infile.nextFloat();
        holding_cost = infile.nextFloat();
        shortage_cost = infile.nextFloat();
        minlag = infile.nextFloat();
        minlag = infile.nextFloat();
        for (i = 1; i <= num_values_demand; ++i)
            prob_distrib_demand[i] = infile.nextFloat();
        

        System.out.printf("Single-product inventory system\n\n");
        System.out.printf("Initial inventory level%24d items\n\n",
                initial_inv_level);
        System.out.printf("Number of demand sizes%25d\n\n", num_values_demand);
        System.out.printf("Distribution function of demand sizes  ");
        for (i = 1; i <= num_values_demand; ++i)
            System.out.printf("%8.3f", prob_distrib_demand[i]);
        System.out.printf("\n\nMean interdemand time%26.2f\n\n", mean_interdemand);
        System.out.printf("Delivery lag range%29.2f to%10.2f months\n\n", minlag,
                maxlag);
        System.out.printf("Length of the simulation%23d months\n\n", num_months);
        System.out.printf("K =%6.1f   i =%6.1f   h =%6.1f   pi =%6.1f\n\n",
                setup_cost, incremental_cost, holding_cost, shortage_cost);
        System.out.printf("Number of policies%29d\n\n", num_policies);
        System.out.printf("                 Average        Average");
        System.out.printf("        Average        Average\n");
        System.out.printf("  Policy       total cost    ordering cost");
        System.out.printf("  holding cost   shortage cost");
        for (i = 1; i <= num_policies; ++i) {

            
            smalls = infile.nextInt();
            bigs = infile.nextInt();
            initialize();

            do {
                timing();
                update_time_avg_stats();
                switch (next_event_type) {
                    case 1:
                        order_arrival();
                        break;
                    case 2:
                        demand();
                        break;
                    case 3:
                        report();
                        break;
                    case 4:
                        evaluate();
                        break;
                }
            } while (next_event_type != 3) ;

        }
        infile.close();
    }


    private void report() {
        float avg_ordering_cost = total_ordering_cost / num_months;
        float avg_holding_cost = holding_cost * area_holding / num_months;
        float avg_shortage_cost = shortage_cost * area_shortage / num_months;
        System.out.printf("\n\n(%3d,%3d)%15.2f%15.2f%15.2f%15.2f",
                smalls, bigs,
                avg_ordering_cost + avg_holding_cost + avg_shortage_cost,
                avg_ordering_cost, avg_holding_cost, avg_shortage_cost);
    }

    private void evaluate() {
        

        if (inv_level < smalls) {

            amount = bigs - inv_level;
            total_ordering_cost += setup_cost + incremental_cost * amount;

            time_next_event[1] = sim_time + uniform(minlag, maxlag);
        }

        time_next_event[4] = (float) (sim_time + 1.0);
    }

    private void demand() {

        inv_level -= random_integer(prob_distrib_demand);

        time_next_event[2] = sim_time + expon(mean_interdemand);
    }

    private void order_arrival() {

        inv_level += amount;

        time_next_event[1] = (float) 1.0e+30;
    }

    private void update_time_avg_stats() {
        float time_since_last_event;

        time_since_last_event = sim_time - time_last_event;
        time_last_event = sim_time;

        if (inv_level < 0)
            area_shortage -= inv_level * time_since_last_event;
        else if (inv_level > 0)
            area_holding += inv_level * time_since_last_event;
    }

    private void timing() {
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
            exit(1);
        }

        sim_time = min_time_next_event;
    }

    private void initialize() {
        sim_time = 0.0F;
        inv_level = initial_inv_level;
        time_last_event = 0.0F;
        total_ordering_cost = 0.0F;
        area_holding = 0.0F;
        area_shortage = 0.0F;

        time_next_event[1] = (float) 1.0e+30;
        time_next_event[2] = sim_time + expon(mean_interdemand);
        time_next_event[3] = num_months;
        time_next_event[4] = 0.0F;
    }

    private float expon(float mean) {

        return (float) (-mean * Math.log(random.nextFloat()));
    }

    int random_integer(float[] prob_distrib)  {
        int i;
        float u = random.nextFloat();

        for (i = 1; u >= prob_distrib[i]; ++i)
            ;
        return i;
    }

    float uniform(float a, float b)   {
        return (float) (a + random.nextFloat() * (b - a));
    }
}