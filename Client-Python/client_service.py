import sys

sys.path.append("../Contract/target/generated-sources/protobuf/python")
import grpc
import TupleSpaces_pb2 as tuplespaces_pb2
import TupleSpaces_pb2_grpc as tuplespaces_pb2_grpc


class ClientService:
    def __init__(self, host_port: str, client_id: int):
  
        self.channel = grpc.insecure_channel(host_port)
        self.stub = tuplespaces_pb2_grpc.TupleSpacesStub(self.channel)


    def read(self, tuple: str):
   
        response = self.stub.read(tuplespaces_pb2.ReadRequest(searchPattern=tuple))
        return response.result

    def put(self, tuple: str):
        response = self.stub.put(tuplespaces_pb2.PutRequest(newTuple=tuple))
        return response

    def take(self, tuple: str):
        response = self.stub.take(tuplespaces_pb2.TakeRequest(searchPattern=tuple))
        return response.result

    def getTupleSpacesState(self):
        response = self.stub.getTupleSpacesState(tuplespaces_pb2.getTupleSpacesStateRequest())
        return response.tuple
    
    def close(self):
        self.channel.close()