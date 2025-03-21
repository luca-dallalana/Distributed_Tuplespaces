from typing import List
import logging
import time

class CommandProcessor:
    SPACE = " "
    BGN_TUPLE = "<"
    END_TUPLE = ">"
    PUT = "put"
    READ = "read"
    TAKE = "take"
    EXIT = "exit"
    GET_TUPLE_SPACES_STATE = "getTupleSpacesState"
    SLEEP = "sleep"

    def __init__(self, client_service):
        self.client_service = client_service
        self.logger = logging.getLogger(__name__)

    def parse_input(self):
        exit_flag = False
        while not exit_flag:
            try:
                line = input("> ").strip()
                split = line.split(self.SPACE)
                command = split[0]

                if command == self.PUT:
                    self.put(split)
                elif command == self.READ:
                    self.read(split)
                elif command == self.TAKE:
                    self.take(split)
                elif command == self.GET_TUPLE_SPACES_STATE:
                    self.get_tuple_spaces_state()
                elif command == self.SLEEP:
                    self.sleep(split)
                elif command == self.EXIT:
                    exit_flag = True
                else:
                    self.print_usage()
            except EOFError:
                break

    def put(self, split: List[str]):
        # check if the input is valid
        if not self.input_is_valid(split):
            self.print_usage()
            return

        # get the tuple
        tuple_data = split[1]
        print("OK")
        self.logger.debug(f"New tuple from PutRequest: {tuple_data}")
        self.client_service.put(tuple_data)


    def read(self, split: List[str]):
        # check if the input is valid
        if not self.input_is_valid(split):
            self.print_usage()
            return

        # get the tuples
        tuple_data = split[1]
        readTuple = self.client_service.read(tuple_data)
        if(readTuple != None):
            print("OK")
            self.logger.debug(f"New tuple from ReadRequest: {tuple_data}")
            print(readTuple)

    def take(self, split: List[str]):
        # check if the input is valid
        if not self.input_is_valid(split):
            self.print_usage()
            return

        # get the tuple
        tuple_data = split[1]
        takenTuple = self.client_service.take(tuple_data)
        if(takenTuple != None):
            print("OK")
            self.logger.debug(f"New tuple from TakeRequest: {tuple_data}")
            print(takenTuple)

    def get_tuple_spaces_state(self):
        self.logger.debug("Fetching Tuple Space State")
        print("OK")
        print(self.client_service.getTupleSpacesState())

    def sleep(self, split: List[str]):
        if (len(split) != 2):
            self.print_usage()
            return

        try:
            timevalue = int(split[1])  
        except ValueError:
            self.print_usage()  
            exit()

        try:
            time.sleep(timevalue)  
        except KeyboardInterrupt:
            raise RuntimeError("Thread interrupted")

    def print_usage(self):
        print("Usage:\n"
              "- put <element[,more_elements]>\n"
              "- read <element[,more_elements]>\n"
              "- take <element[,more_elements]>\n"
              "- getTupleSpacesState\n"
              "- sleep <integer>\n"
              "- exit\n")

    def input_is_valid(self, input_data: List[str]) -> bool:
        if (len(input_data) < 2
                or not input_data[1].startswith(self.BGN_TUPLE)
                or not input_data[1].endswith(self.END_TUPLE)
                or len(input_data) > 2):
            return False
        return True