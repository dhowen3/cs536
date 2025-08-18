# Comment giving name of program and description of function
# Template.s
# Bare-bones outline of MIPS assembly language program

           .data       # variable declarations follow this line
                       # ...
														
           .text       # instructions follow this line	
																	
main:                  

			li	$v0, 1			# load appropriate system call code into register $v0;
							# code for printing integer is 1
			li	$a0, 112
			syscall				# call operating system to perform operation
			li 	$v0, 10	
			syscall		
							# End of program, leave a blank line afterwards to make SPIM happy
							
							
							
							
