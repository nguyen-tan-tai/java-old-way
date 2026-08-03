
java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseSerialGC AllocationDemo
java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseParallelGC AllocationDemo
java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseG1GC AllocationDemo
java -Xms512m -Xmx512m -Xlog:gc* -XX:+UseZGC -XX:+ZGenerational AllocationDemo


jps -l


jstat -gc $(jps -l | grep AllocationDemo | awk '{print $1}') 1000
jstat -gcutil $(jps -l | grep AllocationDemo | awk '{print $1}') 1000
jstat -gccapacity $(jps -l | grep AllocationDemo | awk '{print $1}') 1000
jstat -gcnew $(jps -l | grep AllocationDemo | awk '{print $1}') 1000
jstat -gcold $(jps -l | grep AllocationDemo | awk '{print $1}') 1000

java -Xms256m -Xmx512m -Xlog:gc* -XX:+UseZGC -XX:+ZGenerational -XX:+HeapDumpOnOutOfMemoryError -XX:OnOutOfMemoryError="jcmd %p Thread.print" -XX:OnOutOfMemoryError="kill -3 %p" LeakDemo


java -Xms256m -Xmx512m -Xlog:gc* -XX:+UseZGC -XX:+ZGenerational -XX:StartFlightRecording=filename=./LeakDemo.jfr LeakDemo
jcmd $(jps -l | grep AllocationDemo | awk '{print $1}') JFR.dump filename=LeakDemo.jfr


jcmd $(jps -l | grep LeakDemo | awk '{print $1}') VM.flags
jcmd $(jps -l | grep LeakDemo | awk '{print $1}') VM.info
jcmd $(jps -l | grep LeakDemo | awk '{print $1}') GC.heap_info
jcmd $(jps -l | grep LeakDemo | awk '{print $1}') GC.class_histogram
jcmd $(jps -l | grep LeakDemo | awk '{print $1}') GC.run


jmap -dump:live,format=b,file=heap.hprof $(jps -l | grep LeakDemo | awk '{print $1}')

jstack $(jps -l | grep LeakDemo | awk '{print $1}')