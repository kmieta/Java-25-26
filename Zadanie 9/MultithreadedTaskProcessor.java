import java.util.*;
import java.util.concurrent.*;

public class MultithreadedTaskProcessor implements TaskProcessor {

    public int maxThreads;
    int saveCounter = 0;
    int startCounter = 0;

    public void set(List<Task> tasks, ThreadsFactory factory, ResultConsumer consumer){

        if (tasks.isEmpty()) return;

        BlockingQueue<Integer> bQueue = new ArrayBlockingQueue<>(tasks.size());

        for (int i = 0; i < tasks.size(); i++){ bQueue.add(i); }

        List<Runnable> workers = new ArrayList<>();

        int[] results = new int[tasks.size()];
        boolean[] tasksFinished = new boolean[tasks.size()];

        for(int i = 0; i < maxThreads; i++){

            Runnable worker = new Runnable(){
                public void run(){
                    Integer index;
                    while((index = bQueue.poll()) != null){

                        Task task = tasks.get(index);
                        int result;
                        synchronized(MultithreadedTaskProcessor.this){
                            while(index != startCounter){
                                try {
                                    MultithreadedTaskProcessor.this.wait();
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                    return;
                                }
                            }
                            startCounter++;
                            MultithreadedTaskProcessor.this.notifyAll();
                        }

                        result = task.result();


                        results[index] = result;
                        tasksFinished[index] = true;

                        while(true){
                            boolean saveTask = false;
                            synchronized (MultithreadedTaskProcessor.this){
                                if(index == saveCounter && tasksFinished[index]){
                                    saveCounter++;
                                    saveTask = true;
                                    MultithreadedTaskProcessor.this.notifyAll();
                                } else {
                                    try {
                                        MultithreadedTaskProcessor.this.wait();
                                    } catch(InterruptedException e){
                                        Thread.currentThread().interrupt();
                                    }
                                }
                                if(saveTask == true){
                                    consumer.save(task.id(), results[index]);
                                    break;
                                }
                            }
                        }
                    }
                }
            };
            workers.add(worker);

        }

        List<Thread> arrayThread = factory.createThreads(workers);


        for(Thread th : arrayThread){ th.start(); }


        for(Thread th : arrayThread){
            try {
                th.join();
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }

    };

    public void threadsLimit(int limit){ maxThreads = limit; }

}